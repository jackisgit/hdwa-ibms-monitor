package com.redxun.monitor.core.controller;

import cn.hutool.core.util.StrUtil;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.constants.SystemOperationLogConstant;
import com.redxun.monitor.core.dto.SystemOperationLogRequestDto;
import com.redxun.monitor.core.dto.SystemOperationLogSaveDto;
import com.redxun.monitor.core.service.SystemOperationLogServiceImpl;
import com.redxun.monitor.util.UserInfoUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.logging.LogSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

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

    @ApiOperation(value = "导出日志")
    @PostMapping("/logExport")
    public void logExport(@RequestBody SystemOperationLogRequestDto operationLogRequestDto, HttpServletResponse response) {
        boolean exportFlag = true;
        try {
            operationLogService.logExport(operationLogRequestDto, response);
        } catch (Exception e) {
            log.error("导出日志异常：{}", e.getMessage(), e);
            exportFlag = false;
        } finally {
            try {
                String source = SystemOperationLogConstant.LOG_SOURCE_USER.equals(operationLogRequestDto.getSource()) ? "用户操作日志" : "系统运行日志";
                String content = StrUtil.format("user导出文件：{}*{}", source, exportFlag ? "成功" : "失败");
                operationLogRequestDto.setDetails(content);
                operationLogService.insertExportLog(operationLogRequestDto);
            } catch (Exception e) {
                log.error("导出运行日志，记录日志失败：{}", e.getMessage(), e);
            }
        }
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


}
