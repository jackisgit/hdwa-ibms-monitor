package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

            // 4. 组装 Map 返回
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
     * 查询模版分析数据
     *
     * @param analyseDataDTO
     * @return
     */
    public Object queryTemplateAnalyseData(TemplateAnalyseDataDTO analyseDataDTO) {
        String startDate = analyseDataDTO.getStartTime() + "000000";
        String endDate = analyseDataDTO.getEndTime() + "235959";
        String projectId = analyseDataDTO.getProjectId();
        String precision = analyseDataDTO.getPrecision();


        List<Map<String, Object>> objectList = new ArrayList<>();
        List<CompletableFuture<Void>> projectFutureList = new ArrayList<>();

        List<String> pointCodeList = analyseDataDTO.getPointList().stream().map(TemplatePointDTO::getCode).collect(Collectors.toList());
        // 查询数据
        analyseDataDTO.getObjectList().forEach(objectDTO -> {
            CompletableFuture<Void> projectFuture = CompletableFuture.runAsync(() -> {
                objectDTO.setPointList(new ArrayList<>());
                //每次查询一个点位的数据
                List<Map<String, Object>> objectData = new ArrayList<>();
                analyseDataDTO.getPointList().forEach(pointDTO -> {
                    InfluxDBQueryParam influxDBQueryParam = new InfluxDBQueryParam();
                    influxDBQueryParam.setPoint(pointDTO.getCode());
                    influxDBQueryParam.setObjectId(objectDTO.getId());
                    influxDBQueryParam.setProjectId(projectId);
                    influxDBQueryParam.setStartTime(startDate);
                    influxDBQueryParam.setEndTime(endDate);
                    influxDBQueryParam.setAvgTimeType(precision);
                    influxDBQueryParam.setResultTimeType(1);
                    List<Map<String, String>> list = influxDBService.queryData(influxDBQueryParam);

                    if (CollectionUtils.isNotEmpty(pointDTO.getDataSource())) {
                        Map<String, String> dictMap = parseDictConfig(pointDTO.getDataSource());
                        list.forEach(data -> {
                            String originalValue = data.get(pointDTO.getCode());
                            String normalizedValue = normalizeNumber(originalValue);
                            // 转换显示值
                            data.put(pointDTO.getCode(), dictMap.getOrDefault(normalizedValue, originalValue));
                        });
                    }

                    Map<String,Object> pointMap = new HashMap<>();
                    pointMap.put("dataList", list);
                    pointMap.put("code", pointDTO.getCode());
                    pointMap.put("name", pointDTO.getName());
                    pointMap.put("unit", pointDTO.getUnit());
                    objectData.add(pointMap);

                    //objectDTO.getPointList().add(pointDTO);
                });

                Map<String,Object> objectMap = new HashMap<>();
                objectMap.put("id", objectDTO.getId());
                objectMap.put("localName", objectDTO.getLocalName());
                objectMap.put("classCode", objectDTO.getClassCode());
                objectMap.put("className", objectDTO.getClassName());

                objectMap.put("pointList", objectData);
                objectList.add(objectMap);
            }, influxDBQueryExecutor);
            projectFutureList.add(projectFuture);
        });
        CompletableFuture.allOf(projectFutureList.toArray(new CompletableFuture[0])).join();

        return objectList;
    }

    // 数字标准化方法（统一处理0.0和0等格式）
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


}
