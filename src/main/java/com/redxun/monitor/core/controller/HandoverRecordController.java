package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.EmployeeCalendarDTO;
import com.redxun.monitor.core.dto.HandoverRecordDTO;
import com.redxun.monitor.core.entity.HandoverRecord;
import com.redxun.monitor.core.service.HandoverRecordServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * @author Liurs
 * @version 1.0
 * @description: 交接班记录
 * @date 2023/09/05 14:12
 */
@Slf4j
@RestController
@RequestMapping("/monitor/core/handoverRecord")
@Api(tags = "交接班记录表")
@ClassDefine(title = "交接班记录表",alias = "HandoverRecordController",path = "/monitor/core/handoverRecord",packages = "core",packageName = "子系统名称")
public class HandoverRecordController extends BaseController<HandoverRecord> {

    @Autowired
    HandoverRecordServiceImpl handoverRecordService;


    @Override
    public BaseService getBaseService() {
        return handoverRecordService;
    }

    @Override
    public String getComment() {
        return "交接班记录表";
    }

    @ApiOperation(value = "查询接班记录", notes = "查询接班记录")
    @PostMapping("/queryHandoverRecord")
    public JsonResult<HandoverRecordDTO> queryHandoverRecord(@RequestBody HandoverRecordDTO handoverRecord) {
        return handoverRecordService.queryHandoverRecord(handoverRecord);
    }

    @ApiOperation(value = "新增接班记录", notes = "新增接班记录")
    @PostMapping("/saveHandoverRecord")
    public JsonResult<HandoverRecordDTO> saveHandoverRecord(@RequestBody HandoverRecordDTO handoverRecord) {
        return handoverRecordService.saveHandoverRecord(handoverRecord);
    }

    @ApiOperation(value = "修改接班记录", notes = "新增接班记录")
    @PostMapping("/updateHandoverRecord")
    public JsonResult<HandoverRecordDTO> updateHandoverRecord(@RequestBody HandoverRecordDTO handoverRecord) {
        return handoverRecordService.updateHandoverRecord(handoverRecord);
    }
}

