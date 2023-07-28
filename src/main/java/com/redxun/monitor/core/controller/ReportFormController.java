package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.entity.ReportFormCommon;
import com.redxun.monitor.core.service.ReportFormCommonServiceImpl;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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


}
