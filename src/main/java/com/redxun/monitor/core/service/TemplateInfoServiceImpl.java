package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.core.constant.alarm.CommonConstant;
import com.redxun.core.entity.ConfigSysModuleDto;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.entity.DmpResult;
import com.redxun.core.entity.GroupProjectParam;
import com.redxun.core.feign.ConfigFeignClient;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.core.util.common.StringUtils;
import com.redxun.monitor.core.dto.DataSourceDTO;
import com.redxun.monitor.core.dto.TemplateAnalyseDataDTO;
import com.redxun.monitor.core.dto.TemplateObjectDTO;
import com.redxun.monitor.core.dto.TemplatePointDTO;
import com.redxun.monitor.core.entity.TemplateGroup;
import com.redxun.monitor.core.entity.TemplateInfo;
import com.redxun.monitor.core.mapper.TemplateInfoMapper;
import com.redxun.monitor.influx.entity.InfluxDBQueryParam;
import com.redxun.monitor.influx.service.InfluxDBService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * [数据分析-模版信息]业务服务类
 */
@Slf4j
@Service
public class TemplateInfoServiceImpl extends SuperServiceImpl<TemplateInfoMapper, TemplateInfo> implements BaseService<TemplateInfo> {

    @Resource
    private TemplateInfoMapper templateInfoMapper;

    @Resource
    private ConfigFeignClient configFeignClient;

    @Resource
    private DmpFeignClient dmpFeignClient;

    @Resource
    private TemplateGroupServiceImpl templateGroupService;

    @Resource
    private InfluxDBService influxDBService;

    @Autowired
    private ThreadPoolExecutor influxDBQueryExecutor;

    @Override
    public BaseDao<TemplateInfo> getRepository() {
        return templateInfoMapper;
    }


    /**
     * 新增模版
     *
     * @param templateInfo
     * @return
     */
    public Object addTemplate(TemplateInfo templateInfo) {
        //查询最大排序号
        TemplateInfo maxSort = this.getOne(new QueryWrapper<TemplateInfo>().
                lambda()
                .eq(TemplateInfo::getProjectId, templateInfo.getProjectId())
                .orderByDesc(TemplateInfo::getSort).last("limit 1"));
        templateInfo.setSort(maxSort == null ? 1 : maxSort.getSort() + 1);
        return this.save(templateInfo);
    }


    /**
     * 查询模版列表
     *
     * @param templateInfo
     * @return
     */
    public Object queryTemplateList(TemplateInfo templateInfo) {
        //分组列表
        List<TemplateGroup> groupList = templateGroupService.list(new QueryWrapper<TemplateGroup>()
                .lambda()
                .and(wrapper -> wrapper
                        .eq(TemplateGroup::getProjectId, "0")
                        .or()
                        .eq(TemplateGroup::getProjectId, templateInfo.getProjectId())
                )
                .orderByAsc(TemplateGroup::getSort)
        );

        //模版列表
        List<TemplateInfo> templateInfoList = this.list(new QueryWrapper<TemplateInfo>()
                .lambda()
                .eq(TemplateInfo::getProjectId, templateInfo.getProjectId())
                .like(StringUtils.isNotEmpty(templateInfo.getName()), TemplateInfo::getName, templateInfo.getName())
                .eq(templateInfo.getGroupId() != null && templateInfo.getGroupId() != -1, TemplateInfo::getGroupId, templateInfo.getGroupId())
                .isNull(templateInfo.getGroupId() != null && templateInfo.getGroupId() == -1, TemplateInfo::getGroupId)
                .eq(StringUtils.isNotEmpty(templateInfo.getType()), TemplateInfo::getType, templateInfo.getType())
                .eq(StringUtils.isNotEmpty(templateInfo.getCreateBy()), TemplateInfo::getCreateBy, templateInfo.getCreateBy())
                .orderByAsc(TemplateInfo::getSort)
        );

        //分组列表匹配模版（没有分组的归类到“未分组”）
        Map<Integer, List<TemplateInfo>> templateGroupMap = templateInfoList.stream()
                .collect(Collectors.groupingBy(t ->
                        StringUtils.isEmpty(t.getGroupId()) ? -1 : t.getGroupId()
                ));

        List<JSONObject> result = new ArrayList<>();

        // 处理已有分组
        for (TemplateGroup group : groupList) {
            if (templateGroupMap.get(group.getId()) == null) {
                continue;
            }

            JSONObject groupJson = new JSONObject();
            groupJson.put("groupId", group.getId());
            groupJson.put("groupName", group.getName());
            groupJson.put("templateList", templateGroupMap.getOrDefault(group.getId(), new ArrayList<>()));
            result.add(groupJson);
        }

        // 处理未分组数据
        if (templateGroupMap.get(-1) != null) {
            JSONObject unGroupJson = new JSONObject();
            unGroupJson.put("groupId", -1);
            unGroupJson.put("groupName", "未分组");
            unGroupJson.put("templateList", templateGroupMap.get(-1));
            result.add(unGroupJson);
        }

        return result;
    }

    /**
     * 修改模版
     *
     * @param templateInfo
     * @return
     */
    public Object updateTemplate(TemplateInfo templateInfo) {
        if (templateInfo.getGroupId() == null || templateInfo.getGroupId() == -1) {
            templateInfo.setGroupId(null);
        }
        return this.update(templateInfo);
    }

    /**
     * 删除模版
     *
     * @param id
     * @return
     */
    public Object deleteTemplate(String id) {
        return this.removeById(id);
    }


    /**
     * 查询模版分析参数
     *
     * @param id
     * @return
     */
    public Object queryTemplateAnalyseParams(String id) {
        TemplateInfo templateInfo = this.getById(id);
        List<TemplateObjectDTO> templateObjectDTOS = convertAnalyseParams(templateInfo.getAnalyseParams());
        // 按 classCode 分组
        Map<String, List<TemplateObjectDTO>> grouped = templateObjectDTOS.stream()
                .collect(Collectors.groupingBy(TemplateObjectDTO::getClassCode));
        List<Map<String, Object>> result = new ArrayList<>();
        grouped.forEach((classCode, devices) -> {
            // 1. 收集所有设备的 pointList
            List<TemplatePointDTO> allPoints = devices.stream()
                    .flatMap(d -> {
                        List<TemplatePointDTO> pl = d.getPointList();
                        return pl == null ? Stream.empty() : pl.stream();
                    })
                    .collect(Collectors.toList());
            // 2. 去掉每个设备的原 pointList
            devices.forEach(d -> d.setPointList(null));
            // 3. 合并点位列表 + 去重(code 去重)
            List<TemplatePointDTO> pointList = allPoints.stream()
                    .collect(Collectors.collectingAndThen(
                            Collectors.toMap(
                                    TemplatePointDTO::getCode,   // 按 code 去重
                                    p -> p,
                                    (p1, p2) -> p1               // 冲突时保留第一个
                            ),
                            m -> new ArrayList<>(m.values())
                    ));
            Map<String, Object> groupMap = new HashMap<>();
            groupMap.put("classCode", classCode);
            groupMap.put("className", devices.get(0).getClassName());
            groupMap.put("objectList", devices);
            groupMap.put("pointList", pointList);
            result.add(groupMap);
        });
        return result;
    }

    /**
     * 保存模版视图
     * @param templateInfo
     * @return
     */
    public Object savaTemplateView(TemplateInfo templateInfo) {
        TemplateInfo info = this.getById(templateInfo.getId());
        info.setDefaultView(templateInfo.getDefaultView());
        return this.update(info);
    }

    /**
     * 查询模版分析数据
     *
     * @param analyseDataDTO
     * @return
     */
    public List<Map<String, Object>> queryTemplateAnalyseData(TemplateAnalyseDataDTO analyseDataDTO) {
        String startDate = analyseDataDTO.getStartTime() + "000000";
        String endDate = analyseDataDTO.getEndTime() + "235959";
        String projectId = analyseDataDTO.getProjectId();
        String precision = analyseDataDTO.getPrecision();

        List<Map<String, Object>> objectList = new ArrayList<>();
        List<CompletableFuture<Void>> projectFutureList = new ArrayList<>();
        //日查询实时数据
        if (analyseDataDTO.getDateType() == 1) {
            //点位列表
            List<String> pointCodeList = analyseDataDTO.getPointList().stream().map(TemplatePointDTO::getCode).collect(Collectors.toList());
            analyseDataDTO.getObjectList().forEach(objectDTO -> {
                CompletableFuture<Void> projectFuture = CompletableFuture.runAsync(() -> {
                    //一次查询多个点数据
                    InfluxDBQueryParam influxDBQueryParam = new InfluxDBQueryParam();
                    influxDBQueryParam.setPointList(pointCodeList);
                    influxDBQueryParam.setObjectId(objectDTO.getId());
                    influxDBQueryParam.setProjectId(projectId);
                    influxDBQueryParam.setStartTime(startDate);
                    influxDBQueryParam.setEndTime(endDate);
                    influxDBQueryParam.setAvgTimeType(precision);
                    influxDBQueryParam.setResultTimeType(1);
                    influxDBQueryParam.setFillType(0);
                    List<Map<String, String>> list = influxDBService.queryData(influxDBQueryParam);
                    //拆分每个点位的数据
                    List<Map<String, Object>> pointDataList = new ArrayList<>();
                    for (TemplatePointDTO pointDTO : analyseDataDTO.getPointList()) {
                        String code = pointDTO.getCode();

                        // 提取该点位的所有数据
                        List<Map<String, String>> singlePointList = list.stream()
                                .filter(m -> m.containsKey(code))
                                .map(m -> {
                                    Map<String, String> filtered = new HashMap<>();
                                    filtered.put(code, m.get(code));       // 当前点位的值
                                    filtered.put("time", m.get("time"));   // 保留时间字段
                                    return filtered;
                                })
                                .collect(Collectors.toList());
                        // 如果是枚举类型，需要字典翻译
                        if (("ENUM".equals(pointDTO.getDataType()) || "BOOLEAN".equals(pointDTO.getDataType())) && pointDTO.getDataSource() != null) {
                            Map<String, String> dictMap = parseDictConfig(pointDTO.getDataSource());

                            singlePointList.forEach(data -> {
                                String originalValue = data.get(code);
                                String normalizedValue = normalizeNumber(originalValue);
                                data.put(code, dictMap.getOrDefault(normalizedValue, originalValue));
                            });
                        }

                        // 封装返回结构
                        Map<String, Object> pointMap = new HashMap<>();
                        pointMap.put("code", pointDTO.getCode());
                        pointMap.put("name", pointDTO.getName());
                        pointMap.put("unit", pointDTO.getUnit());
                        pointMap.put("dataType", pointDTO.getDataType());
                        pointMap.put("dataList", singlePointList);

                        pointDataList.add(pointMap);
                    }

                    // 将拆分好的数据放入 objectList
                    Map<String, Object> objectMap = new HashMap<>();
                    objectMap.put("id", objectDTO.getId());
                    objectMap.put("localName", objectDTO.getLocalName());
                    objectMap.put("classCode", objectDTO.getClassCode());
                    objectMap.put("className", objectDTO.getClassName());
                    objectMap.put("pointList", pointDataList);

                    objectList.add(objectMap);
                }, influxDBQueryExecutor);
                projectFutureList.add(projectFuture);
            });
            CompletableFuture.allOf(projectFutureList.toArray(new CompletableFuture[0])).join();
        }
        //月，年查询汇总数据
        else {
            //枚举类型
            List<String> enumPointCodeList = analyseDataDTO.getPointList().stream().filter(pointDTO -> "ENUM".equals(pointDTO.getDataType()) || "BOOLEAN".equals(pointDTO.getDataType())).map(TemplatePointDTO::getCode).collect(Collectors.toList());
            //数值类型
            List<String> numberPointCodeList = analyseDataDTO.getPointList().stream().filter(pointDTO -> "DOUBLE".equals(pointDTO.getDataType()) || "INTEGER".equals(pointDTO.getDataType())).map(TemplatePointDTO::getCode).collect(Collectors.toList());

            //枚举类型和数值类型统计方式不同
            analyseDataDTO.getObjectList().forEach(objectDTO -> {
                CompletableFuture<Void> projectFuture = CompletableFuture.runAsync(() -> {
                    InfluxDBQueryParam influxDBQueryParam = new InfluxDBQueryParam();
                    List<Map<String, Object>> pointDataList = new ArrayList<>();

                    //数值类型，按天统计最大值，最小值，平均值
                    if (CollectionUtils.isNotEmpty(numberPointCodeList)) {
                        influxDBQueryParam.setPointList(numberPointCodeList);
                        influxDBQueryParam.setObjectId(objectDTO.getId());
                        influxDBQueryParam.setProjectId(projectId);
                        influxDBQueryParam.setStartTime(startDate);
                        influxDBQueryParam.setEndTime(endDate);
                        influxDBQueryParam.setAvgTimeType("1d");
                        influxDBQueryParam.setResultTimeType(1);
                        influxDBQueryParam.setFillType(0);
                        List<Map<String, String>> statList = influxDBService.queryStatData(influxDBQueryParam);

                        for (TemplatePointDTO pointDTO : analyseDataDTO.getPointList()) {
                            // 当前点不属于数值型则跳过
                            if (!numberPointCodeList.contains(pointDTO.getCode())) {
                                continue;
                            }

                            String code = pointDTO.getCode();
                            // 提取该点位的统计值
                            List<Map<String, Object>> singleStatList = statList.stream()
                                    .map(m -> {
                                        Map<String, Object> filtered = new HashMap<>();
                                        filtered.put("time", m.get("time"));
                                        filtered.put("max", formatDouble(m.get("max1_" + code)));
                                        filtered.put("min", formatDouble(m.get("min1_" + code)));
                                        filtered.put("avg", formatDouble(m.get("mean1_" + code)));
                                        return filtered;
                                    })
                                    .collect(Collectors.toList());
                            // 填入该点位的统计数据
                            Map<String, Object> pointMap = new HashMap<>();
                            pointMap.put("code", pointDTO.getCode());
                            pointMap.put("name", pointDTO.getName());
                            pointMap.put("unit", pointDTO.getUnit());
                            pointMap.put("dataType", pointDTO.getDataType());
                            pointMap.put("dataList", singleStatList);

                            pointDataList.add(pointMap);
                        }
                    }
                    //枚举类型 分别查处枚举值的统计数量
                    if (CollectionUtils.isNotEmpty(enumPointCodeList)) {
                        for (TemplatePointDTO pointDTO : analyseDataDTO.getPointList()) {
                            // 当前点不属于数值型则跳过
                            if (!enumPointCodeList.contains(pointDTO.getCode())) {
                                continue;
                            }

                            List<Map<String, String>> statList = new ArrayList<>();
                            //查询统计每一个枚举值类型
                            pointDTO.getDataSource().forEach(dataSourceDTO -> {
                                influxDBQueryParam.setPoint(pointDTO.getCode());
                                influxDBQueryParam.setObjectId(objectDTO.getId());
                                influxDBQueryParam.setProjectId(projectId);
                                influxDBQueryParam.setStartTime(startDate);
                                influxDBQueryParam.setEndTime(endDate);
                                influxDBQueryParam.setAvgTimeType("1d");
                                influxDBQueryParam.setResultTimeType(1);
                                influxDBQueryParam.setValue(dataSourceDTO.getCode());
                                statList.addAll(influxDBService.queryStatDataEnum(influxDBQueryParam));
                            });

                            // 枚举统计处理
                            List<Map<String, Object>> resultList = new ArrayList<>();
                            if (statList.isEmpty()) {
                                // 1. statList为空，填充每一天每个枚举值为0
                                List<String> fullDays = getAllDays(startDate, endDate);
                                for (String day : fullDays) {
                                    Map<String, Object> result = new HashMap<>();
                                    result.put("time", day);
                                    List<Map<String, Object>> itemList = new ArrayList<>();
                                    for (DataSourceDTO ds : pointDTO.getDataSource()) {
                                        Map<String, Object> item = new HashMap<>();
                                        item.put("code", ds.getCode());
                                        item.put("name", ds.getName());
                                        item.put("count", 0D);
                                        item.put("percent", 0D);
                                        itemList.add(item);
                                    }
                                    result.put("detail", itemList);
                                    resultList.add(result);
                                }
                                // 填入该点位的统计数据
                                Map<String, Object> pointMap = new HashMap<>();
                                pointMap.put("code", pointDTO.getCode());
                                pointMap.put("name", pointDTO.getName());
                                pointMap.put("unit", pointDTO.getUnit());
                                pointMap.put("dataType", pointDTO.getDataType());
                                pointMap.put("dataList", resultList);
                                pointDataList.add(pointMap);
                            } else {
                                // 2. statList有数据，使用原有逻辑并排序
                                Map<String, Map<String, Double>> dayCountMap = new HashMap<>();
                                for (Map<String, String> row : statList) {
                                    String time = row.get("time"); // yyyy-MM-dd HH:mm:ss
                                    dayCountMap.putIfAbsent(time, new HashMap<>());
                                    Map<String, Double> countMap = dayCountMap.get(time);
                                    for (Map.Entry<String, String> entry : row.entrySet()) {
                                        String key = entry.getKey();
                                        if (key.startsWith("count_")) {
                                            String code = key.substring(key.lastIndexOf("_") + 1);
                                            Double val = Double.valueOf(entry.getValue());
                                            countMap.put(code, countMap.getOrDefault(code, 0D) + val);
                                        }
                                    }
                                }
                                // 计算百分比
                                for (String day : dayCountMap.keySet()) {
                                    Map<String, Double> countMap = dayCountMap.get(day);
                                    double total = 288;
                                    Map<String, Object> result = new HashMap<>();
                                    result.put("time", day);
                                    List<Map<String, Object>> itemList = new ArrayList<>();
                                    for (DataSourceDTO ds : pointDTO.getDataSource()) {
                                        String code = ds.getCode();
                                        double count = countMap.getOrDefault(code, 0D);
                                        double percent = count / total * 100;
                                        Map<String, Object> item = new HashMap<>();
                                        item.put("code", code);
                                        item.put("name", ds.getName());
                                        item.put("count", count);
                                        item.put("percent", new BigDecimal(percent).setScale(2, RoundingMode.HALF_UP).doubleValue());
                                        itemList.add(item);
                                    }
                                    result.put("detail", itemList);
                                    resultList.add(result);
                                }
                                // 排序resultList按time升序
                                resultList.sort((a, b) -> {
                                    String t1 = (String) a.get("time");
                                    String t2 = (String) b.get("time");
                                    return t1.compareTo(t2);
                                });
                                // 填入该点位的统计数据
                                Map<String, Object> pointMap = new HashMap<>();
                                pointMap.put("code", pointDTO.getCode());
                                pointMap.put("name", pointDTO.getName());
                                pointMap.put("unit", pointDTO.getUnit());
                                pointMap.put("dataType", pointDTO.getDataType());
                                pointMap.put("dataList", resultList);
                                pointDataList.add(pointMap);
                            }
                        }
                    }

                    // 将统计结果存入对象结果集中
                    Map<String, Object> objectMap = new HashMap<>();
                    objectMap.put("id", objectDTO.getId());
                    objectMap.put("localName", objectDTO.getLocalName());
                    objectMap.put("classCode", objectDTO.getClassCode());
                    objectMap.put("className", objectDTO.getClassName());
                    objectMap.put("pointList", pointDataList);

                    objectList.add(objectMap);
                }, influxDBQueryExecutor);
                projectFutureList.add(projectFuture);
            });
            CompletableFuture.allOf(projectFutureList.toArray(new CompletableFuture[0])).join();
        }
        return objectList;
    }

    /**
     * 获取所有时间段
     *
     * @param start
     * @param end
     * @return
     */
    private List<String> getAllDays(String start, String end) {
        List<String> days = new ArrayList<>();

        // start: yyyyMMdd000000 → yyyy-MM-dd
        String startDay = start.substring(0, 8);
        String endDay = end.substring(0, 8);

        LocalDate startDate = LocalDate.parse(startDay, DateTimeFormatter.ofPattern("yyyyMMdd"));
        LocalDate endDate = LocalDate.parse(endDay, DateTimeFormatter.ofPattern("yyyyMMdd"));

        while (!startDate.isAfter(endDate)) {
            days.add(startDate.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            startDate = startDate.plusDays(1);
        }

        return days;
    }

    /**
     * 格式化数字
     *
     * @param value
     * @return
     */
    private Double formatDouble(Object value) {
        if (value == null) return null;
        return new BigDecimal(value.toString()).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }


    /**
     * 查询模块树下的设备类型列表
     *
     * @param projectId
     * @return
     */
    public Object queryModelEquipmentTreeList(String projectId) {
        GroupProjectParam groupProjectParam = new GroupProjectParam();
        groupProjectParam.setProjectId(projectId);
        groupProjectParam.setGroupCode("WD");

        //查询模块树
        List<ConfigSysModuleDto> configSysModule = configFeignClient.findConfigSysModuleTreeListFeign(groupProjectParam);

        //去掉system节点
        for (ConfigSysModuleDto module : configSysModule) {
            if (module.getChildren() != null && !module.getChildren().isEmpty()) {

                // 过滤掉 objType = system 的节点
                List<ConfigSysModuleDto> filteredChildren = module.getChildren().stream()
                        .filter(child -> !"system".equals(child.getObjType()))
                        .collect(java.util.stream.Collectors.toList());
                module.setChildren(filteredChildren);
            }
        }
        return configSysModule;
    }

    /**
     * 查询模块树下的系统列表
     *
     * @param projectId
     * @return
     */
    public Object queryModelSystemTreeList(String projectId) {
        GroupProjectParam groupProjectParam = new GroupProjectParam();
        groupProjectParam.setProjectId(projectId);
        groupProjectParam.setGroupCode("WD");

        //查询模块树
        List<ConfigSysModuleDto> configSysModule = configFeignClient.findConfigSysModuleTreeListFeign(groupProjectParam);

        //去掉equipment节点
        for (ConfigSysModuleDto module : configSysModule) {
            if (module.getChildren() != null && !module.getChildren().isEmpty()) {

                // 过滤掉 objType = equipment 的节点
                List<ConfigSysModuleDto> filteredChildren = module.getChildren().stream()
                        .filter(child -> !"equipment".equals(child.getObjType()))
                        .collect(java.util.stream.Collectors.toList());
                module.setChildren(filteredChildren);
            }
        }
        return configSysModule;
    }


    /**
     * 查询对象列表
     *
     * @param params
     * @return
     */
    public Object queryObjectList(Map<String, String> params) {
        DmpInParam dmpInParam = new DmpInParam();
        dmpInParam.setProjectId(params.get(CommonConstant.PROJECT_ID));
        JSONObject condition = new JSONObject();
        JSONObject subCondition = new JSONObject();
        subCondition.put(CommonConstant.IBMS_SCENE_CODE, params.get(CommonConstant.IBMS_SCENE_CODE));
        subCondition.put(CommonConstant.IBMS_CLASS_CODE, params.get(CommonConstant.IBMS_CLASS_CODE));
        condition.put(CommonConstant.CRITERIA, subCondition);
        dmpInParam.setCondition(condition);
        DmpResult<JSONArray> jsonArrayDmpResult = dmpFeignClient.listObjectDataFeign(dmpInParam);

        JSONArray sourceArray = jsonArrayDmpResult.getData();
        List<TemplateObjectDTO> list = new ArrayList<>();

        if (sourceArray != null) {
            for (int i = 0; i < sourceArray.size(); i++) {
                JSONObject src = sourceArray.getJSONObject(i);
                TemplateObjectDTO templateObjectDTO = new TemplateObjectDTO();
                templateObjectDTO.setLocalName(src.getString(CommonConstant.LOCAL_NAME));
                templateObjectDTO.setIbmsSceneCode(src.getString(CommonConstant.IBMS_SCENE_CODE));
                templateObjectDTO.setClassCode(src.getString(CommonConstant.CLASS_CODE));
                templateObjectDTO.setClassName(src.getString("aliasName"));
                templateObjectDTO.setIbmsClassCode(src.getString(CommonConstant.IBMS_CLASS_CODE));
                templateObjectDTO.setId(src.getString(CommonConstant.ID));
                templateObjectDTO.setLocalId(src.getString(CommonConstant.LOCAL_ID));
                templateObjectDTO.setProjectId(src.getString(CommonConstant.PROJECT_ID));
                list.add(templateObjectDTO);
            }
        }
        return list;
    }

    /**
     * 查询点位列表
     *
     * @param params
     * @return
     */
    public Object queryPointList(Map<String, String> params) {
        DmpInParam dmpInParam = new DmpInParam();
        dmpInParam.setProjectId(params.get(CommonConstant.PROJECT_ID));
        JSONObject condition = new JSONObject();
        condition.put(CommonConstant.IBMS_SCENE_CODE, params.get(CommonConstant.IBMS_SCENE_CODE));
        condition.put(CommonConstant.IBMS_CLASS_CODE, params.get(CommonConstant.IBMS_CLASS_CODE));
        dmpInParam.setCondition(condition);

        DmpResult<JSONArray> jsonArrayDmpResult = this.dmpFeignClient.listPointDefinerFeign(dmpInParam);

        JSONArray sourceArray = jsonArrayDmpResult.getData();
        List<TemplatePointDTO> list = new ArrayList<>();

        if (sourceArray != null) {
            for (int i = 0; i < sourceArray.size(); i++) {
                JSONObject src = sourceArray.getJSONObject(i);
                TemplatePointDTO templatePointDTO = new TemplatePointDTO();
                templatePointDTO.setId(src.getString(CommonConstant.ID));
                templatePointDTO.setCode(src.getString("code"));
                templatePointDTO.setName(src.getString(CommonConstant.NAME_STR));
                templatePointDTO.setDataType(src.getString("dataType"));
                templatePointDTO.setProjectId(src.getString(CommonConstant.PROJECT_ID));
                templatePointDTO.setClassCode(src.getString(CommonConstant.CLASS_CODE));
                templatePointDTO.setUnit(src.getString("unit"));
                templatePointDTO.setDataSource(src.get("dataSource") == null ? null : src.getJSONArray("dataSource").toJavaList(DataSourceDTO.class));

                list.add(templatePointDTO);
            }
        }
        return list;
    }

    /**
     * 转换多参数对比分析参数
     *
     * @param rawData
     * @return
     */
    public List<TemplateObjectDTO> convertAnalyseParams(Object rawData) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            // 1. 先序列化成 JSON 字符串
            String json = mapper.writeValueAsString(rawData);
            // 2. 再反序列化成 List<TemplateObjectDTO>
            List<TemplateObjectDTO> list = mapper.readValue(
                    json,
                    new TypeReference<List<TemplateObjectDTO>>() {
                    }
            );
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }


    /**
     * 导出多参数对比分析 Excel
     */
    public void exportTemplateAnalyseData(
            TemplateAnalyseDataDTO analyseDataDTO,
            HttpServletResponse response) throws Exception {

        // 1. 先调用你已有的查询方法，拿到 objectList 数据
        List<Map<String, Object>> objectList = queryTemplateAnalyseData(analyseDataDTO);

        // 2. 创建 Excel
        XSSFWorkbook wb = new XSSFWorkbook();
        org.apache.poi.ss.usermodel.CellStyle titleStyle = wb.createCellStyle();
        org.apache.poi.ss.usermodel.Font titleFont = wb.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 13);
        titleStyle.setFont(titleFont);
        titleStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
        titleStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
        titleStyle.setWrapText(true);

        org.apache.poi.ss.usermodel.CellStyle centerStyle = wb.createCellStyle();
        centerStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
        centerStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
        centerStyle.setWrapText(true);

        org.apache.poi.ss.usermodel.CellStyle numberStyle = wb.createCellStyle();
        numberStyle.cloneStyleFrom(centerStyle);
        org.apache.poi.ss.usermodel.DataFormat format = wb.createDataFormat();
        numberStyle.setDataFormat(format.getFormat("0.00"));

        boolean isDay = analyseDataDTO.getDateType() == 1;

        for (TemplatePointDTO pointDTO : analyseDataDTO.getPointList()) {

            String sheetName = pointDTO.getName();
            if (sheetName.length() > 25) sheetName = sheetName.substring(0, 25);
            Sheet sheet = wb.createSheet(sheetName);

            // 1. 写表头（带样式）
            Row header = sheet.createRow(0);
            org.apache.poi.ss.usermodel.Cell c0 = header.createCell(0);
            c0.setCellValue("时间");
            c0.setCellStyle(titleStyle);

            int colIndex = 1;
            // 设备列头
            for (Map<String, Object> obj : objectList) {
                String localName = obj.get("localName").toString();
                if (isDay) {
                    String title = localName + "-" + pointDTO.getName();
                    if (StringUtils.isNotBlank(pointDTO.getUnit())) {
                        title += "(" + pointDTO.getUnit() + ")";
                    }
                    org.apache.poi.ss.usermodel.Cell cell = header.createCell(colIndex++);
                    cell.setCellValue(title);
                    cell.setCellStyle(titleStyle);
                } else {
                    if ("DOUBLE".equals(pointDTO.getDataType()) || "INTEGER".equals(pointDTO.getDataType())) {
                        String prefix = localName + "-" + pointDTO.getName();
                        org.apache.poi.ss.usermodel.Cell cell1 = header.createCell(colIndex++);
                        cell1.setCellValue(prefix + "-最大值（" + pointDTO.getUnit() + "）");
                        cell1.setCellStyle(titleStyle);
                        org.apache.poi.ss.usermodel.Cell cell2 = header.createCell(colIndex++);
                        cell2.setCellValue(prefix + "-最小值（" + pointDTO.getUnit() + "）");
                        cell2.setCellStyle(titleStyle);
                        org.apache.poi.ss.usermodel.Cell cell3 = header.createCell(colIndex++);
                        cell3.setCellValue(prefix + "-平均值（" + pointDTO.getUnit() + "）");
                        cell3.setCellStyle(titleStyle);
                    } else if ("ENUM".equals(pointDTO.getDataType()) || "BOOLEAN".equals(pointDTO.getDataType())) {
                        for (DataSourceDTO ds : pointDTO.getDataSource()) {
                            org.apache.poi.ss.usermodel.Cell cell = header.createCell(colIndex++);
                            cell.setCellValue(localName + "-" + pointDTO.getName() + "-" + ds.getName() + "（%）");
                            cell.setCellStyle(titleStyle);
                        }
                    }
                }
            }

            // 2. 收集所有时间点（所有设备的时间并集）
            Set<String> timeSet = new TreeSet<>();
            for (Map<String, Object> obj : objectList) {
                List<Map<String, Object>> pointList =
                        (List<Map<String, Object>>) obj.get("pointList");
                for (Map<String, Object> p : pointList) {
                    if (p.get("code").equals(pointDTO.getCode())) {
                        List<Map<String, Object>> dataList =
                                (List<Map<String, Object>>) p.get("dataList");
                        for (Map<String, Object> d : dataList) {
                            timeSet.add(d.get("time").toString());
                        }
                    }
                }
            }

            List<String> timeList = new ArrayList<>(timeSet);
            Collections.sort(timeList);

            // 3. 写入每一行（带内容样式/数值格式）
            int rowIndex = 1;
            for (String time : timeList) {
                Row row = sheet.createRow(rowIndex++);
                org.apache.poi.ss.usermodel.Cell timeCell = row.createCell(0);
                timeCell.setCellValue(time);
                timeCell.setCellStyle(centerStyle);

                colIndex = 1;
                for (Map<String, Object> obj : objectList) {
                    List<Map<String, Object>> pointList =
                            (List<Map<String, Object>>) obj.get("pointList");
                    Map<String, Object> targetPoint = null;
                    for (Map<String, Object> p : pointList) {
                        if (p.get("code").equals(pointDTO.getCode())) {
                            targetPoint = p;
                            break;
                        }
                    }
                    if (targetPoint == null) continue;
                    List<Map<String, Object>> dataList =
                            (List<Map<String, Object>>) targetPoint.get("dataList");
                    Map<String, Object> rowData = dataList.stream()
                            .filter(d -> time.equals(d.get("time")))
                            .findFirst()
                            .orElse(null);
                    if (isDay) {
                        String v = rowData == null ? "" :
                                rowData.get(pointDTO.getCode()) == null ? "" :
                                        rowData.get(pointDTO.getCode()).toString();
                        org.apache.poi.ss.usermodel.Cell cell = row.createCell(colIndex++);
                        cell.setCellValue(v);
                        cell.setCellStyle(centerStyle);
                    } else {
                        if ("DOUBLE".equals(pointDTO.getDataType()) || "INTEGER".equals(pointDTO.getDataType())) {
                            double max = getDouble(rowData, "max");
                            double min = getDouble(rowData, "min");
                            double avg = getDouble(rowData, "avg");
                            org.apache.poi.ss.usermodel.Cell cell1 = row.createCell(colIndex++);
                            cell1.setCellValue(max);
                            cell1.setCellStyle(numberStyle);
                            org.apache.poi.ss.usermodel.Cell cell2 = row.createCell(colIndex++);
                            cell2.setCellValue(min);
                            cell2.setCellStyle(numberStyle);
                            org.apache.poi.ss.usermodel.Cell cell3 = row.createCell(colIndex++);
                            cell3.setCellValue(avg);
                            cell3.setCellStyle(numberStyle);
                        } else {
                            for (DataSourceDTO ds : pointDTO.getDataSource()) {
                                List<Map<String, Object>> detailList =
                                        rowData == null ? null : (List<Map<String, Object>>) rowData.get("detail");
                                double percent = 0D;
                                if (detailList != null) {
                                    for (Map<String, Object> item : detailList) {
                                        if (ds.getCode().equals(item.get("code"))) {
                                            Object p = item.get("percent");
                                            percent = p == null ? 0D : Double.parseDouble(p.toString());
                                            break;
                                        }
                                    }
                                }
                                org.apache.poi.ss.usermodel.Cell cell = row.createCell(colIndex++);
                                cell.setCellValue(percent);
                                cell.setCellStyle(numberStyle);
                            }
                        }
                    }
                }
            }

            // 4. 列宽自适应（根据所有内容自动）
            int totalCol = header.getLastCellNum();
            for (int i = 0; i < totalCol; i++) {
                int maxWidth = 0;
                for (int r = 0; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row != null) {
                        org.apache.poi.ss.usermodel.Cell cell = row.getCell(i);
                        if (cell != null) {
                            String cellValue = "";
                            switch (cell.getCellType()) {
                                case STRING:
                                    cellValue = cell.getStringCellValue();
                                    break;
                                case NUMERIC:
                                    cellValue = String.valueOf(cell.getNumericCellValue());
                                    break;
                                default:
                                    cellValue = "";
                                    break;
                            }
                            int len = cellValue != null ? cellValue.getBytes().length : 0;
                            if (len > maxWidth) maxWidth = len;
                        }
                    }
                }
                // 256 = 1字符
                int width = (maxWidth + 2) * 256;
                sheet.setColumnWidth(i, Math.min(width, 10000));
            }
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition",
                "attachment; filename=分析数据.xlsx");
        wb.write(response.getOutputStream());
        wb.close();
    }

    /**
     * 获取Double
     *
     * @param row
     * @param key
     * @return
     */
    private double getDouble(Map<String, Object> row, String key) {
        if (row == null || row.get(key) == null) return 0D;
        try {
            return Double.parseDouble(row.get(key).toString());
        } catch (Exception e) {
            return 0D;
        }
    }


    /**
     * 去除无效小数位
     *
     * @param value
     * @return
     */
    private String normalizeNumber(String value) {
        try {
            // 统一转为Double再去除无效小数位
            double num = Double.parseDouble(value);
            if (num == (long) num) {
                return String.format("%d", (long) num); // 整数格式
            }
            return String.format("%.1f", num); // 保留一位小数
        } catch (Exception e) {
            return value; // 非数字保持原样
        }
    }

    /**
     * 解析字典配置
     *
     * @param dataSource
     * @return
     */
    private Map<String, String> parseDictConfig(List<DataSourceDTO> dataSource) {
        return dataSource.stream()
                .collect(Collectors.toMap(
                        DataSourceDTO::getCode,
                        DataSourceDTO::getName,
                        (a, b) -> a
                ));
    }


}
