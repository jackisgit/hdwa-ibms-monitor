
package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.annotation.MethodDefine;
import com.redxun.common.annotation.ParamDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.constant.HttpMethodConstants;
import com.redxun.monitor.core.dto.LogicalGroupingDTO;
import com.redxun.monitor.core.dto.LogicalObjectInfoDTO;
import com.redxun.monitor.core.entity.LogicalObjectInfo;
import com.redxun.monitor.core.service.LogicalObjectInfoServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;


@Slf4j
@RestController
@RequestMapping("/monitor/core/logicalObject")
@Api(tags = "逻辑编组对象表")
@ClassDefine(title = "逻辑编组对象表",alias = "logicalObjectController",path = "/monitor/core/logicalObject",packages = "core",packageName = "子系统名称")
public class LogicalObjectInfoController extends BaseController<LogicalObjectInfo> {

    @Autowired
    LogicalObjectInfoServiceImpl logicalObjectService;


@Override
public BaseService getBaseService() {
return logicalObjectService;
}

@Override
public String getComment() {
return "逻辑编组对象表";
}

    @MethodDefine(
            title = "修改逻辑编组",
            path = "/updateLogicalObject",
            method = HttpMethodConstants.POST,
            params = {@ParamDefine(
                    title = "条件",
                    varName = "queryData"
            )}
    )
    @ApiOperation(
            value = "修改逻辑编组",
            notes = "根据条件修改逻辑编组"
    )
    @PostMapping("/updateLogicalObject")
    public JsonResult updateLogicalObject(@RequestBody LogicalObjectInfoDTO queryData) throws Exception {

        return logicalObjectService.updateLogicalObject(queryData);
    }


    @ApiOperation(value = "查询逻辑编组下设备", notes = "查询逻辑编组下设备")
    @PostMapping("/queryLogicalObjectDTO")
    public JsonResult queryLogicalObjectDTO(@Valid @RequestBody LogicalObjectInfoDTO logicalObjectDTO) throws Exception {
        return logicalObjectService.queryLogicalObjectDTO(logicalObjectDTO);
    }
}

