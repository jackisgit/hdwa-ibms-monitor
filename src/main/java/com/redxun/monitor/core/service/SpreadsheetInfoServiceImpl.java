
package com.redxun.monitor.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.core.constant.alarm.CommonConstant;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.feign.DmpFeignClient;
import com.redxun.core.util.common.StringUtils;
import com.redxun.monitor.core.dto.DataSourceDTO;
import com.redxun.monitor.core.dto.FloorTreeDTO;
import com.redxun.monitor.core.dto.SpreadsheetObjectDTO;
import com.redxun.monitor.core.dto.SpreadsheetPointDTO;
import com.redxun.monitor.core.entity.SpreadsheetInfo;
import com.redxun.monitor.core.mapper.SpreadsheetInfoMapper;
import com.redxun.monitor.influx.entity.InfluxDBQueryParam;
import com.redxun.monitor.influx.service.InfluxDBService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

/**
 * [合规报表-报表信息]业务服务类
 */
@Service
public class SpreadsheetInfoServiceImpl extends SuperServiceImpl<SpreadsheetInfoMapper, SpreadsheetInfo> implements BaseService<SpreadsheetInfo> {

    @Resource
    private SpreadsheetInfoMapper spreadsheetInfoMapper;

    @Resource
    private DmpFeignClient dmpFeignClient;

    @Resource
    private InfluxDBService influxDBService;

    @Autowired
    private ThreadPoolExecutor influxDBQueryExecutor;

    @Override
    public BaseDao<SpreadsheetInfo> getRepository() {
        return spreadsheetInfoMapper;
    }

    /**
     * 查询报表列表
     *
     * @param spreadsheetInfo
     * @return
     */
    public JsonResult<?> listData(SpreadsheetInfo spreadsheetInfo) {
        List<SpreadsheetInfo> list = this.list(
                new QueryWrapper<SpreadsheetInfo>()
                        .lambda()
                        .select(SpreadsheetInfo::getId, SpreadsheetInfo::getName, SpreadsheetInfo::getQueryTimeStart, SpreadsheetInfo::getQueryTimeEnd)
                        .eq(SpreadsheetInfo::getProjectId, spreadsheetInfo.getProjectId())
                        .eq(SpreadsheetInfo::getGroupId, spreadsheetInfo.getGroupId())
                        .like(StringUtils.isNotEmpty(spreadsheetInfo.getName()), SpreadsheetInfo::getName, spreadsheetInfo.getName())
                        .eq(StringUtils.isNotEmpty(spreadsheetInfo.getType()), SpreadsheetInfo::getType, spreadsheetInfo.getType())
                        .eq(StringUtils.isNotEmpty(spreadsheetInfo.getQueryType()), SpreadsheetInfo::getQueryType, spreadsheetInfo.getQueryType())
                        .eq(StringUtils.isNotEmpty(spreadsheetInfo.getQueryTimeStart()), SpreadsheetInfo::getQueryTimeStart, spreadsheetInfo.getQueryTimeStart())
        );
        return new JsonResult<>().setData(list);
    }

    /**
     * 新增报表
     *
     * @param spreadsheetInfo
     * @return
     */
    public JsonResult<?> add(SpreadsheetInfo spreadsheetInfo) {
        //查询最大序号
        SpreadsheetInfo maxSort = this.getOne(
                new QueryWrapper<SpreadsheetInfo>()
                        .lambda()
                        .eq(SpreadsheetInfo::getProjectId, spreadsheetInfo.getProjectId())
                        .orderByDesc(SpreadsheetInfo::getSort).last("limit 1"));
        spreadsheetInfo.setSort(maxSort == null ? 1 : maxSort.getSort() + 1);
        this.save(spreadsheetInfo);
        return JsonResult.Success();
    }

    /**
     * 修改报表
     *
     * @param spreadsheetInfo
     * @return
     */
    public JsonResult<?> updateSpreadsheetInfo(SpreadsheetInfo spreadsheetInfo) {
        SpreadsheetInfo spreadsheetInfo1 = this.getById(spreadsheetInfo.getId());
        if (spreadsheetInfo1 == null) {
            return JsonResult.Fail("报表不存在");
        }
        return new JsonResult<>().setData(this.updateById(spreadsheetInfo));
    }

    /**
     * 删除报表
     *
     * @param id
     * @return
     */
    public JsonResult<?> delete(String id) {
        SpreadsheetInfo spreadsheetInfo = this.getById(id);
        if (spreadsheetInfo == null) {
            return JsonResult.Fail("报表不存在");
        }
        return new JsonResult<>().setData(this.removeById(id));
    }

    /**
     * 复制报表
     *
     * @param id
     * @return
     */
    public JsonResult<?> copy(String id) {
        SpreadsheetInfo spreadsheetInfo = this.getById(id);
        if (spreadsheetInfo == null) {
            return JsonResult.Fail("报表不存在");
        }
        SpreadsheetInfo maxSort = this.getOne(
                new QueryWrapper<SpreadsheetInfo>()
                        .lambda()
                        .eq(SpreadsheetInfo::getProjectId, spreadsheetInfo.getProjectId())
                        .orderByDesc(SpreadsheetInfo::getSort).last("limit 1"));
        spreadsheetInfo.setSort(maxSort == null ? 1 : maxSort.getSort() + 1);
        spreadsheetInfo.setId(null);
        spreadsheetInfo.setCreateTime(null);
        spreadsheetInfo.setUpdateTime(null);
        return new JsonResult<>().setData(this.save(spreadsheetInfo));
    }

    /**
     * 查询报表数据
     *
     * @param id
     * @return
     */
    public JsonResult<?> queryData(String id) {
        SpreadsheetInfo spreadsheetInfo = this.getById(id);
        if (spreadsheetInfo == null) {
            return JsonResult.Fail("报表不存在");
        }

        String projectId = spreadsheetInfo.getProjectId();
        String startDate = spreadsheetInfo.getQueryTimeStart();
        String endDate = spreadsheetInfo.getQueryTimeEnd();

        String precision;
        //15m
        if (spreadsheetInfo.getQueryType() == 1) {
            precision = "15m";
        } //小时
        else if (spreadsheetInfo.getQueryType() == 2) {
            precision = spreadsheetInfo.getTimeInterval() + "h";
        }//天
        else if (spreadsheetInfo.getQueryType() == 3) {
            precision = "24h";
            startDate = spreadsheetInfo.getQueryTimeStart() + "000000";
            endDate = spreadsheetInfo.getQueryTimeEnd() + "235959";
        } else {
            precision = "15m";
        }

        Map<String, Object> resultMap = new HashMap<>();
        List<Map<String, Object>> objectList = new ArrayList<>();
        List<CompletableFuture<Void>> projectFutureList = new ArrayList<>();
        //LinkedHashMap 转为 SpreadsheetObjectDTO
        List<SpreadsheetObjectDTO> spreadsheetObjectDTOList = JSONArray.parseArray(
                JSON.toJSONString(spreadsheetInfo.getQueryParams()),
                SpreadsheetObjectDTO.class
        );
        String finalPrecision = precision;
        String finalStartDate = startDate;
        String finalEndDate = endDate;
        spreadsheetObjectDTOList.forEach(objectDTO -> {
            CompletableFuture<Void> projectFuture = CompletableFuture.runAsync(() -> {
                //点位列表
                List<String> pointCodeList = objectDTO.getPointList().stream().map(SpreadsheetPointDTO::getCode).collect(Collectors.toList());
                //一次查询多个点数据
                InfluxDBQueryParam influxDBQueryParam = new InfluxDBQueryParam();
                influxDBQueryParam.setPointList(pointCodeList);
                influxDBQueryParam.setObjectId(objectDTO.getId());
                influxDBQueryParam.setProjectId(projectId);
                influxDBQueryParam.setStartTime(finalStartDate);
                influxDBQueryParam.setEndTime(finalEndDate);
                influxDBQueryParam.setAvgTimeType(finalPrecision);
                influxDBQueryParam.setResultTimeType(1);
                influxDBQueryParam.setFillType(0);
                List<Map<String, String>> list = influxDBService.queryData(influxDBQueryParam);
                //拆分每个点位的数据
                List<Map<String, Object>> pointDataList = new ArrayList<>();
                for (SpreadsheetPointDTO pointDTO : objectDTO.getPointList()) {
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

        resultMap.put("dataList", objectList);

        //标题
        Integer queryType = spreadsheetInfo.getQueryType();
        Integer timeInterval = spreadsheetInfo.getTimeInterval();
        List<String> titleList = new ArrayList<>();
        titleList.add("对象名称");
        titleList.add("数据名称");
        titleList.addAll(buildTimeTitleList(
                queryType,
                finalStartDate,
                finalEndDate,
                timeInterval
        ));
        resultMap.put("titleList", titleList);

        return new JsonResult<>().setData(resultMap);

    }

    /**
     * 查询楼层下的对象列表
     *
     * @return
     */
    public JsonResult<?> queryObjectListByFloor(Map<String, String> params) {

        // ================== 1. 查询楼层 ==================
        DmpInParam dmpInParam = new DmpInParam();
        dmpInParam.setProjectId(params.get(CommonConstant.PROJECT_ID));

        JSONObject condition = new JSONObject();
        JSONObject subCondition = new JSONObject();
        subCondition.put(CommonConstant.OBJ_TYPE, CommonConstant.FLOOR);
        condition.put(CommonConstant.CRITERIA, subCondition);
        dmpInParam.setCondition(condition);

        JSONArray floorArray = dmpFeignClient
                .listObjectDataFeign(dmpInParam)
                .getData();

        // 楼层 Map：floorId -> FloorTreeDTO
        Map<String, FloorTreeDTO> floorMap = new HashMap<>();

        if (floorArray != null) {
            for (int i = 0; i < floorArray.size(); i++) {
                JSONObject src = floorArray.getJSONObject(i);

                FloorTreeDTO floor = new FloorTreeDTO();
                floor.setId(src.getString(CommonConstant.ID));
                floor.setLocalName(src.getString(CommonConstant.LOCAL_NAME));
                floor.setSn(src.getInteger(CommonConstant.sn));

                floorMap.put(floor.getId(), floor);
            }
        }

        // ================== 2. 查询设备 ==================
        dmpInParam = new DmpInParam();
        dmpInParam.setProjectId(params.get(CommonConstant.PROJECT_ID));

        condition = new JSONObject();
        subCondition = new JSONObject();
        subCondition.put(CommonConstant.IBMS_SCENE_CODE, params.get(CommonConstant.IBMS_SCENE_CODE));
        subCondition.put(CommonConstant.IBMS_CLASS_CODE, params.get(CommonConstant.IBMS_CLASS_CODE));
        condition.put(CommonConstant.CRITERIA, subCondition);
        dmpInParam.setCondition(condition);

        JSONArray equipArray = dmpFeignClient
                .listObjectDataFeign(dmpInParam)
                .getData();

        if (equipArray != null) {
            for (int i = 0; i < equipArray.size(); i++) {
                JSONObject src = equipArray.getJSONObject(i);

                String floorId = src.getString(CommonConstant.FLOOR_ID);
                FloorTreeDTO floor = floorMap.get(floorId);
                if (floor == null) {
                    continue;
                }

                SpreadsheetObjectDTO device = new SpreadsheetObjectDTO();
                device.setId(src.getString(CommonConstant.ID));
                device.setLocalName(src.getString(CommonConstant.LOCAL_NAME));
                device.setIbmsSceneCode(src.getString(CommonConstant.IBMS_SCENE_CODE));
                device.setIbmsClassCode(src.getString(CommonConstant.IBMS_CLASS_CODE));
                device.setClassCode(src.getString(CommonConstant.CLASS_CODE));
                device.setClassName(src.getString(CommonConstant.ALIAS_NAME));
                device.setLocalId(src.getString(CommonConstant.LOCAL_ID));
                device.setProjectId(src.getString(CommonConstant.PROJECT_ID));
                device.setSort2(src.getInteger(CommonConstant.SORT_2));

                floor.getDevices().add(device);
            }
        }

        // ================== 3. 排序 ==================
        List<FloorTreeDTO> result = new ArrayList<>(floorMap.values());

        // 楼层排序
        result.sort(Comparator.comparing(FloorTreeDTO::getSn));

        // 设备排序
        result.forEach(f ->
                f.getDevices().sort(Comparator.comparing(SpreadsheetObjectDTO::getSort2))
        );

        return new JsonResult<>().setData(result);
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

    /**
     * 构建时间标题列表
     *
     * @param queryType
     * @param startDate
     * @param endDate
     * @param timeInterval
     * @return
     */
    private List<String> buildTimeTitleList(
            int queryType,
            String startDate,
            String endDate,
            Integer timeInterval // 小时用，15分钟/天可传 null
    ) {
        List<String> titleList = new ArrayList<>();

        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        DateTimeFormatter minuteFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        DateTimeFormatter hourFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00");
        DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        LocalDateTime start = LocalDateTime.parse(startDate, dateTimeFormatter);
        LocalDateTime end = LocalDateTime.parse(endDate, dateTimeFormatter);

        switch (queryType) {
            // 15分钟
            case 1:
                while (!start.isAfter(end)) {
                    titleList.add(start.format(minuteFormatter));
                    start = start.plusMinutes(15);
                }
                break;

            // 若干小时
            case 2:
                int hours = timeInterval == null ? 1 : timeInterval;
                while (!start.isAfter(end)) {
                    titleList.add(start.format(hourFormatter));
                    start = start.plusHours(hours);
                }
                break;

            // 天
            case 3:
                while (!start.isAfter(end)) {
                    titleList.add(start.format(dayFormatter));
                    start = start.plusDays(1);
                }
                break;

            default:
                break;
        }

        return titleList;
    }


}
