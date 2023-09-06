package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.EmployeeCalendarDTO;
import com.redxun.monitor.core.dto.SchedulePlanDTO;
import com.redxun.monitor.core.entity.SchedulePlan;
import com.redxun.monitor.core.service.SchedulePlanServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.List;

/**
 * @author Liurs
 * @version 1.0
 * @description: 排班计划表
 * @date 2023/09/01 08:49
 */
@Slf4j
@RestController
@RequestMapping("/monitor/core/schedulePlan")
@Api(tags = "排班计划表")
@ClassDefine(title = "排班计划表",alias = "SchedulePlanController",path = "/monitor/core/schedulePlan",packages = "core",packageName = "子系统名称")
public class SchedulePlanController extends BaseController<SchedulePlan> {

    @Autowired
    SchedulePlanServiceImpl schedulePlanService;


    @Override
    public BaseService getBaseService() {
        return schedulePlanService;
    }

    @Override
    public String getComment() {
        return "排班计划表";
    }

    @ApiOperation(value = "查询排班日历", notes = "查询排班日历")
    @PostMapping("/querySchedulingCalendar")
    public JsonResult<EmployeeCalendarDTO> querySchedulingCalendar(@RequestParam("scheduleMonth")
                                                                   @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate scheduleMonth) {
        return schedulePlanService.querySchedulingCalendar(scheduleMonth);
    }

    @ApiOperation(value = "查询排班计划", notes = "查询排班计划")
    @PostMapping("/querySchedulePlanList")
    public JsonResult<List<SchedulePlanDTO>> list( @RequestParam("projectId") String projectId,
                                                   @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate scheduleMonth) {
        return schedulePlanService.querySchedulePlanList(projectId, scheduleMonth);
    }

    @ApiOperation(value = "修改排班", notes = "修改排班")
    @PostMapping("/updateSchedulePlan/{id}/{shiftType}")
    public JsonResult update(@PathVariable("id") Long id,
                                       @PathVariable("shiftType") String shiftType) {
        return schedulePlanService.updateSchedulePlan(id, shiftType);
    }

    @ApiOperation(value = "导出排班计划模板", notes = "导出排班计划模板")
    @PostMapping("/exportSchedulePlanTemplate")
    public void exportTemplate(HttpServletResponse response,
                               @RequestParam("projectId") String projectId,
                               @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate scheduleMonth) {
        schedulePlanService.exportSchedulePlanTemplate(response, projectId, scheduleMonth);
    }
}

