package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.SystemOperationLogRequestDto;
import com.redxun.monitor.core.service.SystemOperationLogServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author szj
 * @createTime 2023/9/7
 * @description 运行日志控制器
 */

@Slf4j
@RestController
@RequestMapping("/monitor/core/systemOperationLog")
@Api(tags = "运行日志")
@ClassDefine(title = "运行日志",alias = "systemOperationLogController",path = "/monitor/core/systemOperationLog",packages = "core",packageName = "子系统名称")
public class SystemOperationLogController {

    @Autowired
    SystemOperationLogServiceImpl operationLogService;

    @ApiOperation(value = "运行日志分页查询", notes = "运行日志分页查询")
    @PostMapping(value = "/queryPage", produces = "application/json")
    public JsonResult queryPage(@RequestBody SystemOperationLogRequestDto operationLogRequestDto) {
        try {
            return JsonResult.getSuccessResult(operationLogService.queryPage(operationLogRequestDto));
        } catch (Exception e) {
            log.error("运行日志分页查询异常：", e);
        }
        return JsonResult.getFailResult("运行日志分页查询异常");
    }


}
