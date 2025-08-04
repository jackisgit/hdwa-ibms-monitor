package com.redxun.monitor.core.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.core.dto.SystemOperationLogSaveDto;
import com.redxun.monitor.core.dto.LogicalGroupingDTO;
import com.redxun.monitor.core.dto.LogicalObjectInfoDTO;
import com.redxun.monitor.core.dto.TemperatureControlDTO;
import com.redxun.monitor.core.mapper.EnergyQuotaDataMapper;
import com.redxun.monitor.core.service.*;
import com.redxun.monitor.core.vo.RatedDataVO;
import com.redxun.monitor.influx.service.InfluxDBMoveIotDataServiceImpl;
import com.redxun.monitor.influx.service.InfluxDBReportFormCommonServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Liurs
 * @version 1.0
 * @description: 提供边端接口
 * @date 2023/09/11 11:08
 */
@Slf4j
@RestController
@RequestMapping("/openApi")
@Api(tags = "开放接口")
@ClassDefine(title = "开放接口", alias = "OpenApiController", path = "/monitor/core/openApi", packages = "core", packageName = "开放接口")
public class OpenApiController {

    @Autowired
    LogicalGroupingServiceImpl logicalGroupingService;

    @Autowired
    LogicalObjectInfoServiceImpl logicalObjectService;

    @Autowired
    ReportFormCommonServiceImpl reportFormCommonService;

    @Autowired
    private InfluxDBReportFormCommonServiceImpl influxDBReportFormCommonService;

    @Autowired
    private InfluxDBMoveIotDataServiceImpl influxDBMoveIotDataService;

    @Autowired
    private EnergyQuotaDataMapper ratedDataMapper;

    @Autowired
    SystemOperationLogServiceImpl operationLogService;

    @Autowired
    private EnergyQuotaDataServiceImpl energyQuotaDataService;

    @Autowired
    private CustomerNumberServiceImpl customerNumberService;

    @Value("${useInfluxDB}")
    private boolean useInfluxDB;

    /**
     * 查询专业-系统类型-逻辑编组
     * 使用方：sdk
     *
     * @param queryData 查询条件
     * @return
     */
    @ApiOperation(value = "查询逻辑编组", notes = "根据条件查询查询逻辑编组")
    @PostMapping("/queryLogicalGrouping")
    public JsonResult<List<LogicalGroupingDTO>> queryLogicalGrouping(@RequestBody LogicalGroupingDTO queryData) {
        return logicalGroupingService.queryLogicalGrouping(queryData);
    }

    /**
     * 查询空调末端一级逻辑编组下的设备
     * 使用方：sdk
     *
     * @param logicalObjectDTO 查询条件
     * @return
     */
    @ApiOperation(value = "查询空调末端一级逻辑编组下的设备", notes = "查询空调末端一级逻辑编组下的设备")
    @PostMapping("/queryLogicalObject")
    public JsonPageResult queryLogicalObject(@Valid @RequestBody LogicalObjectInfoDTO logicalObjectDTO) {
        return logicalObjectService.queryLogicalObject(logicalObjectDTO);
    }

    /***
     * 查询dmp点位数量
     * 使用方：实施平台
     * @return
     */
    @ApiOperation(value = "查询dmp点位数量", notes = "查询dmp点位数量")
    @GetMapping("/queryDmpData")
    public JsonResult queryDmpData(@RequestParam String projectId) {
        return reportFormCommonService.queryDmpData(projectId);
    }

    /**
     * 查询日能耗额定值
     *
     * @param queryTime
     * @return
     */
    @ApiOperation(value = "查询日能耗额定值", notes = "查询日能耗额定值")
    @GetMapping("/queryRatedData")
    List<RatedDataVO> queryRatedData(String queryTime, String projectId) {
        return energyQuotaDataService.openQueryRatedData(queryTime, projectId);
    }


    @ApiOperation(value = "查询月能耗额定值", notes = "查询月能耗额定值")
    @PostMapping("/queryMonthSumRatedData")
    public RatedDataVO queryMonthSumRatedData(String queryTime, String projectId) {
        return ratedDataMapper.queryMonthSumRatedData(queryTime, projectId);
    }

    /**
     * 查询年能耗额定值
     *
     * @param queryTime
     * @return
     */
    @ApiOperation(value = "查询年能耗额定值", notes = "查询年能耗额定值")
    @GetMapping("/queryYearSumRatedData")
    RatedDataVO queryYearSumRatedData(String queryTime, String projectId) {
        return ratedDataMapper.queryYearSumRatedData(queryTime, projectId);
    }


    /**
     * 查询所有楼层平均温度 （用于无温控点位的广场）
     *
     * @param projectId
     * @return
     */
    @ApiOperation(value = "查询所有楼层平均温度", notes = "查询所有楼层平均温度-用于无温控点位的广场")
    @GetMapping("/queryFloorData")
    public List<TemperatureControlDTO> queryFloorData(String projectId) {
        JSONArray buildingArray = logicalGroupingService.queryBuilding(projectId);
        Map<String, String> floorMap = new HashMap<>(16);
        if (!CollectionUtils.isEmpty(buildingArray)) {
            buildingArray.forEach(building -> {
                JSONObject buildingObject = JSONObject.parseObject(JSONObject.toJSONString(building));
                String buildingId = buildingObject.getString("id");
                JSONArray jsonArray = logicalGroupingService.queryFloor(projectId, buildingId);
                jsonArray.forEach(floor -> {
                    JSONObject floorObject = JSONObject.parseObject(JSONObject.toJSONString(floor));
                    String floorId = floorObject.getString("id");
                    String floorName = floorObject.getString("localName");
                    floorMap.put(floorId, floorName);
                });
            });
        }

        if (useInfluxDB) {
            return influxDBReportFormCommonService.queryFloorData(projectId, floorMap);
        } else {
            return reportFormCommonService.queryFloorData(projectId, floorMap);
        }
    }


    /**
     * 查询指定楼层历史温度 用于无温控点位的广场
     *
     * @param projectId
     * @param floorId
     * @return
     */
    @ApiOperation(value = "查询指定楼层历史温度", notes = "查询指定楼层历史温度 用于无温控点位的广场")
    @GetMapping("/getHourlyTemperature")
    public List<Map<String, String>> getHourlyTemperature(String projectId, String floorId) {
        if (useInfluxDB) {
            return influxDBReportFormCommonService.getHourlyTemperature(projectId, floorId);
        } else {
            return reportFormCommonService.getHourlyTemperature(projectId, floorId);
        }
    }

    /**
     * 查询所有楼层平均温度 （用于无温控点位的广场）（influxDB）
     *
     * @param projectId
     * @return
     */
    @ApiOperation(value = "查询所有楼层平均温度", notes = "查询所有楼层平均温度-用于无温控点位的广场")
    @GetMapping("/influxDB/queryFloorData")
    public List<TemperatureControlDTO> queryInfluxDBFloorData(String projectId) {
        JSONArray buildingArray = logicalGroupingService.queryBuilding(projectId);
        Map<String, String> floorMap = new HashMap<>(16);
        if (!CollectionUtils.isEmpty(buildingArray)) {
            buildingArray.forEach(building -> {
                JSONObject buildingObject = JSONObject.parseObject(JSONObject.toJSONString(building));
                String buildingId = buildingObject.getString("id");
                JSONArray jsonArray = logicalGroupingService.queryFloor(projectId, buildingId);
                jsonArray.forEach(floor -> {
                    JSONObject floorObject = JSONObject.parseObject(JSONObject.toJSONString(floor));
                    String floorId = floorObject.getString("id");
                    String floorName = floorObject.getString("localName");
                    floorMap.put(floorId, floorName);
                });
            });
        }

        return influxDBReportFormCommonService.queryFloorData(projectId, floorMap);
    }

    /**
     * 查询指定楼层历史温度 用于无温控点位的广场（influxDB）
     *
     * @param projectId
     * @param floorId
     * @return
     */
    @ApiOperation(value = "查询指定楼层历史温度", notes = "查询指定楼层历史温度 用于无温控点位的广场")
    @GetMapping("/influxDB/getHourlyTemperature")
    public List<Map<String, String>> getInfluxDBHourlyTemperature(String projectId, String floorId) {
        return influxDBReportFormCommonService.getHourlyTemperature(projectId, floorId);
    }


    /**
     * 查询今日能耗额定值
     *
     * @param queryTime
     * @return
     */
    @ApiOperation(value = "查询今日能耗额定值", notes = "查询今日能耗额定值")
    @GetMapping("/queryDaySumRatedData")
    RatedDataVO queryDaySumRatedData(String queryTime, String projectId) {
        return ratedDataMapper.queryDaySumRatedData(queryTime, projectId);
    }

    @ApiOperation(value = "运行日志批量保存", notes = "运行日志批量保存")
    @PostMapping(value = "/insertBatch", produces = "application/json")
    public JsonResult insertBatch(@RequestBody List<SystemOperationLogSaveDto> logSaveDtoList) {
        try {
            operationLogService.insertBatch(logSaveDtoList);
            return JsonResult.Success();
        } catch (Exception e) {
            log.error("运行日志批量保存异常：", e);
        }
        return JsonResult.getFailResult("运行日志批量保存异常");
    }

    @ApiOperation(value = "运行日志保存", notes = "运行日志保存")
    @PostMapping(value = "/insert", produces = "application/json")
    public JsonResult insert(@RequestBody SystemOperationLogSaveDto logSaveDto) {
        try {
            operationLogService.insertBatch(Arrays.asList(logSaveDto));
            return JsonResult.Success();
        } catch (Exception e) {
            log.error("运行日志保存异常：", e);
        }
        return JsonResult.getFailResult("运行日志保存异常");
    }


    /**
     * 迁移iot数据 iotDB->influxDB
     *
     * @param param
     * @return
     */
    @ApiOperation(value = "迁移iot数据", notes = "迁移iot数据")
    @PostMapping(value = "/moveIotData", produces = "application/json")
    public void moveIotData(@RequestBody Map<String, String> param) {
        influxDBMoveIotDataService.moveIotData(param);
    }

    /**
     * 迁移influxDB数据 influxDB->influxDB
     *
     * @param param
     * @return
     */
    @ApiOperation(value = "迁移influxDB数据", notes = "迁移iot数据")
    @PostMapping(value = "/moveInfluxDB", produces = "application/json")
    public void moveInfluxDB(@RequestBody Map<String, String> param) {
        influxDBMoveIotDataService.moveInfluxDB(param);
    }


    @ApiOperation(value = "查询客流统计数据", notes = "查询客流统计数据")
    @GetMapping("/queryCustomerNumber")
    public JsonResult queryCustomerNumber(String projectId) {
        return JsonResult.Success().setData(customerNumberService.getCustomerNumber(projectId));
    }
}
