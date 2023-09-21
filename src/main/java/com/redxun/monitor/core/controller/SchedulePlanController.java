package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.EmployeeCalendarDTO;
import com.redxun.monitor.core.dto.HandoverRecordDTO;
import com.redxun.monitor.core.dto.SchedulePlanDTO;
import com.redxun.monitor.core.entity.SchedulePlan;
import com.redxun.monitor.core.service.SchedulePlanServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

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

    @ApiOperation(value = "修改排班计划", notes = "修改排班计划")
    @PostMapping("/updateSchedulePlan/{id}/{shiftType}")
    public JsonResult update(@PathVariable("id") Long id,
                                       @PathVariable("shiftType") String shiftType) {
        return schedulePlanService.updateSchedulePlan(id, shiftType);
    }

    @ApiOperation(value = "导出排班计划模板", notes = "导出排班计划模板")
    @PostMapping("/exportSchedulePlanTemplate")
    public void exportSchedulePlanTemplate(HttpServletResponse response,
                               @RequestParam("projectId") String projectId,
                               @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate scheduleMonth) {
        schedulePlanService.exportSchedulePlanTemplate(response, projectId, scheduleMonth);
    }

    @ApiOperation(value = "导入排班计划表", notes = "导入排班计划表")
    @PostMapping("/importSchedulePlanTemplate")
    public JsonResult importSchedulePlanTemplate(@RequestParam("file") MultipartFile file,
                                           @RequestParam("projectId") String projectId,
                                           @RequestParam("scheduleMonth") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate scheduleMonth) throws Exception {
        if (Objects.isNull(file)) {
            return JsonResult.Fail("模板文件不能为空");
        }
        String fileName = file.getOriginalFilename().toLowerCase();
        if (!(fileName.endsWith("xls") || fileName.endsWith("xlsx"))) {
            return JsonResult.Fail("模板文件格式错误");
        }
        if (StringUtils.isBlank(projectId)) {
            return JsonResult.Fail("项目id不能为空");
        }
        if (Objects.isNull(scheduleMonth)) {
            return JsonResult.Fail("排班日期不能为空");
        }
        return schedulePlanService.importSchedulePlanTemplate(file, projectId, scheduleMonth);
    }


    @ApiOperation(value = "查询接班记录", notes = "查询接班记录")
    @PostMapping("/queryOnDutyPersonnel")
    public JsonResult queryOnDutyPersonnel(@RequestParam("projectId") String projectId,
                                           @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate scheduleMonth) {
        return schedulePlanService.queryOnDutyPersonnel(projectId, scheduleMonth);
    }

}


