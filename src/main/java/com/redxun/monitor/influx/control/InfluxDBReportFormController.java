package com.redxun.monitor.influx.control;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.*;
import com.redxun.monitor.core.entity.ReportFormCommon;
import com.redxun.monitor.core.model.EquipListModel;
import com.redxun.monitor.influx.service.InfluxDBReportFormCommonServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


@Slf4j
@RestController
@RequestMapping("/monitor/core/reportForm/influxDB")
@Api(tags = "influxDB报表")
@ClassDefine(title = "influxDB报表", alias = "ReportFormController", path = "/monitor/core/reportForm/influxDB", packages = "core", packageName = "influxDB报表")
public class InfluxDBReportFormController {

    @Autowired
    InfluxDBReportFormCommonServiceImpl influxDBReportFormCommonService;

    /**
     * 查询常用报表模板
     *
     * @param projectId   项目ID
     * @param projectCode 项目编码
     * @return
     */
    @ApiOperation(value = "查询常用报表模板", notes = "查询常用报表模板")
    @GetMapping("/queryReportFormCommon")
    public JsonResult<ReportFormCommon> queryReportFormCommon(@RequestParam String projectId,
                                                              @RequestParam String projectCode) {
        return influxDBReportFormCommonService.queryReportFormCommon(projectId, projectCode);
    }

    /**
     * 查询设备类型下-设备列表信息(常用报表)
     *
     * @param equipListRequestDto
     * @return
     */
    @ApiOperation(value = "查询设备类型下-设备列表信息", notes = "查询设备类型下-设备列表信息(常用报表)")
    @PostMapping("/queryEquipListByClassCode")
    public JsonResult<EquipListModel> queryEquipListByClassCode(@RequestBody EquipListRequestDTO equipListRequestDto) {
        return influxDBReportFormCommonService.queryEquipListByClassCode(equipListRequestDto);
    }

    /**
     * 查询设备类型下-设备列表信息
     * 传ibmsClassCode和ibmsSceneCode
     *
     * @param equipListRequestDto
     * @return
     */
    @ApiOperation(value = "查询设备类型下-设备列表信息", notes = "查询设备类型下-设备列表信息")
    @PostMapping("/queryEquipList")
    public JsonResult<EquipListModel> queryEquipList(@RequestBody EquipListRequestDTO equipListRequestDto) {
        return influxDBReportFormCommonService.queryEquipList(equipListRequestDto);
    }

    /**
     * 查询设备报表数据
     *
     * @param reportFormDataDto
     * @return
     */
    @ApiOperation(value = "查询设备报表数据", notes = "查询设备报表数据")
    @PostMapping("/queryReportFormData")
    public JsonResult<EquipListModel> queryReportFormData(@RequestBody ReportFormDataDTO reportFormDataDto) {
        return influxDBReportFormCommonService.queryReportFormData(reportFormDataDto);
    }

    /**
     * 导出设备报表数据
     *
     * @return
     */
    @ApiOperation(value = "导出设备报表数据", notes = "导出设备报表数据")
    @PostMapping("/exportReportFormData")
    public void exportReportFormData(@RequestBody ReportFormDataExportDTO reportFormDataExportDto, HttpServletResponse response) throws IOException {
        influxDBReportFormCommonService.exportReportFormData(reportFormDataExportDto, response);
    }

    /**
     * 环境品质平均历史曲线图
     *
     * @return
     */
    @ApiOperation(value = "环境品质平均历史曲线图", notes = "环境品质平均历史曲线图")
    @PostMapping("/curveAvg")
    public JsonResult queryReportHistoryCureAvg(@RequestBody QueryReportHistoryCurveAvgDTO queryReportHistoryCurveDto) {
        return influxDBReportFormCommonService.queryReportHistoryCureAvg(queryReportHistoryCurveDto);
    }

    /**
     * 单点历史曲线图
     *
     * @return
     */
    @ApiOperation(value = "单点历史曲线图", notes = "单点历史曲线图")
    @PostMapping("/curve")
    public JsonResult queryReportHistoryCure(@RequestBody QueryReportHistoryCurveDTO queryReportHistoryCurveDto) {
        return influxDBReportFormCommonService.queryReportHistoryCure(queryReportHistoryCurveDto);
    }

    /**
     * 系统图历史回放
     *
     * @return
     */
    @ApiOperation(value = "系统图历史回放", notes = "系统图历史回放")
    @PostMapping("/queryReportHistoryPlayback")
    public JsonResult queryReportHistoryPlayback(@RequestBody ReportFormDataDTO reportFormDataDto) {
        return influxDBReportFormCommonService.queryReportHistoryPlayback(reportFormDataDto);
    }

    /**
     * 列表回放查询
     *
     * @return
     */
    @ApiOperation(value = "列表回放查询", notes = "列表回放查询")
    @PostMapping("/queryReportListPlayback")
    public JsonResult queryReportListPlayback(@RequestBody QueryReportListPlaybackDTO reportFormDataDto) {
        return influxDBReportFormCommonService.queryReportListPlayback(reportFormDataDto);
    }

    /**
     * 列表回放导出
     *
     * @return
     */
    @ApiOperation(value = "列表回放导出", notes = "列表回放导出")
    @PostMapping("/exportReportListPlayback")
    public void exportReportListPlayback(HttpServletResponse response,
                                         @RequestBody QueryReportListPlaybackDTO reportFormDataDto) {
        influxDBReportFormCommonService.exportReportListPlayback(reportFormDataDto, response);
    }

    /***
     * 查询dmp点位
     *
     * @return
     */
    @ApiOperation(value = "查询dmp点位数据", notes = "查询dmp点位数据")
    @PostMapping("/queryDmp")
    public void queryDmp() {
        influxDBReportFormCommonService.queryDmp();
    }

    /***
     * 查询dmp点位数量
     *
     * @return
     */
    @ApiOperation(value = "查询dmp点位数量", notes = "查询dmp点位数量")
    @GetMapping("/queryDmpData")
    public JsonResult queryDmpData(@RequestParam String projectId) {
        return influxDBReportFormCommonService.queryDmpData(projectId);
    }

}
