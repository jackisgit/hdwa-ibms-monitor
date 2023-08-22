package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.EquipListRequestDTO;
import com.redxun.monitor.core.dto.ReportFormDataDto;
import com.redxun.monitor.core.dto.ReportFormDataExportDto;
import com.redxun.monitor.core.entity.ReportFormCommon;
import com.redxun.monitor.core.model.EquipListModel;
import com.redxun.monitor.core.service.ReportFormCommonServiceImpl;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author Liurs
 * @version 1.0
 * @description: 报表相关接口
 * @date 2023/7/27 11:08
 */
@Slf4j
@RestController
@RequestMapping("/monitor/core/reportForm")
@Api(tags = "报表")
@ClassDefine(title = "报表",alias = "ReportFormController",path = "/monitor/core/reportForm",packages = "core",packageName = "报表")
public class ReportFormController {

    @Autowired
    ReportFormCommonServiceImpl reportFormCommonService;

    /**
     * 查询常用报表模板
     *
     * @param projectId 项目ID
     * @param projectCode 项目编码
     * @return
     */
    @GetMapping("/queryReportFormCommon")
    public JsonResult<ReportFormCommon> queryReportFormCommon(@RequestParam String projectId,
                                                              @RequestParam String projectCode) {
        return reportFormCommonService.queryReportFormCommon(projectId, projectCode);
    }

    /**
     * 查询设备类型下-设备列表信息
     *
     * @param equipListRequestDto
     * @return
     */
    @PostMapping("/queryEquipListByClassCode")
    public JsonResult<EquipListModel> queryEquipListByClassCode(@RequestBody EquipListRequestDTO equipListRequestDto) {
        return reportFormCommonService.queryEquipListByClassCode(equipListRequestDto);
    }

    /**
     * 查询设备报表数据
     *
     * @param reportFormDataDto
     * @return
     */
    @PostMapping("/queryReportFormData")
    public JsonResult<EquipListModel> queryReportFormData(@RequestBody ReportFormDataDto reportFormDataDto) {
        return reportFormCommonService.queryReportFormData(reportFormDataDto);
    }


    /**
     * 导出设备报表数据
     *
     * @return
     */
    @PostMapping("/exportReportFormData")
    public void exportReportFormData(@RequestBody ReportFormDataExportDto reportFormDataExportDto, HttpServletResponse response) throws IOException {
        reportFormCommonService.exportReportFormData(reportFormDataExportDto, response);
    }

}
