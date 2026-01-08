package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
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
import java.util.Map;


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



    @ApiOperation(value = "查询空调末端一级逻辑编组下的设备", notes = "查询空调末端一级逻辑编组下的设备")
    @PostMapping("/queryLogicalObject")
    public JsonPageResult queryLogicalObject(@Valid @RequestBody LogicalObjectInfoDTO logicalObjectDTO) {
        return logicalObjectService.queryLogicalObject(logicalObjectDTO);
    }

    @ApiOperation(value = "查询空调末端一级逻辑编组下（未编组设备）", notes = "查询空调末端一级逻辑编组下（未编组设备）")
    @PostMapping("/queryLogicalObjectNotGrouping")
    public JsonPageResult queryLogicalObjectNotGrouping(@Valid @RequestBody LogicalObjectInfoDTO logicalObjectDTO) {
        return logicalObjectService.queryLogicalObjectNotGrouping(logicalObjectDTO);
    }

    //TODO 删除
    @ApiOperation(value = "修改逻辑编组", notes = "根据条件修改逻辑编组")
    @PostMapping("/updateLogicalObject")
    public JsonResult updateLogicalObject(@RequestBody LogicalObjectInfoDTO queryData) throws Exception {
        return logicalObjectService.updateLogicalObject(queryData);
    }

    @ApiOperation(value = "查询逻辑编组下设备(已编组)", notes = "查询逻辑编组下设备（照明）")
    @PostMapping("/queryLogicalLoopObjectDetails")
    public JsonResult queryLogicalLoopObjectDetails(@Valid @RequestBody LogicalObjectInfoDTO logicalObjectDTO) {
        return logicalObjectService.queryLogicalLoopObjectDetails(logicalObjectDTO);
    }

    @ApiOperation(value = "查询照明下设备(未编组)", notes = "查询照明下设备")
    @PostMapping("/queryLightingObject")
    public JsonResult queryLightingObject(@Valid @RequestBody LogicalObjectInfoDTO logicalObjectDTO) {
        return logicalObjectService.queryLightingObject(logicalObjectDTO);
    }

    @ApiOperation(value = "模式调用", notes = "模式调用")
    @PostMapping("/selectCountByEquipType")
    public Integer selectCountByEquipType(@RequestParam String projectId,
                                          @RequestParam String ibmsSceneCode,
                                          @RequestParam String ibmsClassCode) {
        return logicalObjectService.selectCountByEquipType(projectId, ibmsSceneCode, ibmsClassCode);
    }



    @ApiOperation(value = "查询全部设备及一级编组", notes = "查询空调末端一级逻辑编组下全部设备")
    @PostMapping("/queryLogicalObjectAllGrouping")
    public JsonPageResult queryLogicalObjectAllGrouping(@Valid @RequestBody LogicalObjectInfoDTO logicalObjectDTO) {
        return logicalObjectService.queryLogicalObjectAllGrouping(logicalObjectDTO);
    }

    @ApiOperation(value = "查询一级编组设备", notes = "查询一级编组设备")
    @PostMapping("/queryObjectByLogicalGrouping")
    public JsonPageResult queryObjectByLogicalGrouping(@Valid @RequestBody LogicalObjectInfoDTO logicalObjectDTO) {
        return logicalObjectService.queryObjectByLogicalGrouping(logicalObjectDTO);
    }

    @ApiOperation(value = "修改逻辑编组", notes = "根据条件修改逻辑编组(空调末端)")
    @PostMapping("/batchUpdateLogicalObject")
    public JsonResult batchUpdateLogicalObject(@RequestBody LogicalObjectInfoDTO objectDTO) throws Exception {
        return logicalObjectService.batchUpdateLogicalObject(objectDTO);
    }

    @ApiOperation(value = "移动编组", notes = "移动编组")
    @PostMapping("/moveLogical")
    public JsonResult<?> moveLogical(@RequestBody Map<String, String> params) {
        return  logicalObjectService.moveLogical(params);
    }
}

