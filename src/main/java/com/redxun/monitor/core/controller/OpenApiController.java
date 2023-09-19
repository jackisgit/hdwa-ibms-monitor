package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.LogicalGroupingDTO;
import com.redxun.monitor.core.dto.LogicalObjectInfoDTO;
import com.redxun.monitor.core.service.LogicalGroupingServiceImpl;
import com.redxun.monitor.core.service.LogicalObjectInfoServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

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
@ClassDefine(title = "开放接口",alias = "OpenApiController",path = "/monitor/core/openApi",packages = "core",packageName = "开放接口")
public class OpenApiController {


    @Autowired
    LogicalGroupingServiceImpl logicalGroupingService;

    @Autowired
    LogicalObjectInfoServiceImpl logicalObjectService;


    /**
     * 查询专业-系统类型-逻辑编组
     *
     * @param queryData 查询条件
     * @return
     */
    @ApiOperation(value = "查询逻辑编组", notes = "根据条件查询查询逻辑编组")
    @PostMapping("/queryLogicalGrouping")
    public JsonResult<List<LogicalGroupingDTO>> queryLogicalGrouping(@RequestBody LogicalGroupingDTO queryData){
        return logicalGroupingService.queryLogicalGrouping(queryData);
    }


    @ApiOperation(value = "查询空调末端一级逻辑编组下的设备", notes = "查询空调末端一级逻辑编组下的设备")
    @PostMapping("/queryLogicalObject")
    public JsonPageResult queryLogicalObject(@Valid @RequestBody LogicalObjectInfoDTO logicalObjectDTO) {
        return logicalObjectService.queryLogicalObject(logicalObjectDTO);
    }
}
