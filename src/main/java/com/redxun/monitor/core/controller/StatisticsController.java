package com.redxun.monitor.core.controller;

import com.alibaba.fastjson.JSONObject;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.service.StatisticsServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @author abao
 * @since 2025/3/24
 */
@Slf4j
@RestController
@RequestMapping("/monitor/core/statics")
@Api(tags = "数据大屏")
@ClassDefine(title = "数据大屏", alias = "StatisticsController", path = "/monitor/core/statics", packages = "core", packageName = "数据大屏")
public class StatisticsController {

    @Autowired
    private StatisticsServiceImpl statisticsService;

    @ApiOperation(value = "查询基础信息", notes = "查询基础信息")
    @GetMapping("/basicInfo")
    public JsonResult<JSONObject> basicInfo() {
        return new JsonResult<JSONObject>().setData(statisticsService.basicInfo());
    }

    @ApiOperation(value = "子系统在线状态", notes = "子系统在线状态")
    @GetMapping("/systemStatus")
    public JsonResult<JSONObject> systemStatus() {
        JSONObject map = new JSONObject();
        map.put("eastArea", 100);
        map.put("southArea", 100);
        map.put("westArea", 100);
        map.put("northArea", 100);
        return new JsonResult<JSONObject>().setData(map);
    }

    @ApiOperation(value = "模块子系统在线状态", notes = "模块子系统在线状态")
    @GetMapping("/moduleStatus")
    public JsonResult<JSONObject> moduleStatus() {
        JSONObject map = new JSONObject();
        map.put("equipment", 100);
        map.put("secure", 100);
        map.put("environment", 100);
        map.put("energy", 100);
        map.put("operate", 100);
        return new JsonResult<JSONObject>().setData(map);
    }

    @ApiOperation(value = "查询客流数据", notes = "查询客流数据")
    @GetMapping("/passengerFlow")
    public JsonResult<JSONObject> passengerFlow() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
        String time = now.format(formatter);
        return new JsonResult<JSONObject>().setData(statisticsService.passengerFlow(time.substring(0, 8) + "0000", time));
    }

    @ApiOperation(value = "查询环境品质", notes = "查询环境品质")
    @GetMapping("/environmentalQuality")
    public JsonResult environmentalQuality(@RequestParam() Integer type) {
        return new JsonResult<>().setData(statisticsService.environmentalQuality(type));
    }


    @ApiOperation(value = "查询环境品质合格率", notes = "查询环境品质合格率")
    @GetMapping("/environmentalQualityProject")
    public JsonResult environmentalQualityProject() {
        return new JsonResult<>().setData(statisticsService.environmentalQualityProject());
    }


    @ApiOperation(value = "查询故障率", notes = "查询故障率")
    @GetMapping("/equipmentFault")
    public JsonResult equipmentFault() {
        return new JsonResult<>().setData(statisticsService.equipmentFault());
    }


    @ApiOperation(value = "查询子系统在线状态", notes = "查询子系统在线状态")
    @GetMapping("/systemStatusProject")
    public JsonResult systemStatusProject() {
        return new JsonResult<>().setData(statisticsService.systemStatusProject());
    }

    @ApiOperation(value = "查询能源使用率", notes = "查询能源使用率")
    @GetMapping("/queryEnergyQuotaData")
    public JsonResult queryEnergyQuotaData() {
        return new JsonResult<>().setData(statisticsService.queryEnergyQuotaData());
    }

    @ApiOperation(value = "综合评分排行", notes = "综合评分排行")
    @GetMapping("/comprehensiveScore")
    public JsonResult comprehensiveScore() {
        return new JsonResult<>().setData(statisticsService.comprehensiveScore());
    }

    @ApiOperation(value = "大区综合评分", notes = "大区综合评分")
    @GetMapping("/regionComprehensiveScore")
    public JsonResult regionComprehensiveScore() {
        return new JsonResult<>().setData(statisticsService.regionComprehensiveScore());
    }

}
