package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.monitor.core.entity.ShiftTypeConfig;
import com.redxun.monitor.core.service.ShiftTypeConfigServiceImpl;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;


/**
 * @author Liurs
 * @version 1.0
 * @description: 交接班班次
 * @date 2023/7/27 11:08
 */
@Slf4j
@RestController
@RequestMapping("/monitor/core/shiftTypeConfig")
@Api(tags = "交接班班次")
@ClassDefine(title = "交接班班次",alias = "ShiftTypeConfigController",path = "/monitor/core/shiftTypeConfig",packages = "core",packageName = "子系统名称")
public class ShiftTypeConfigController extends BaseController<ShiftTypeConfig> {

    @Autowired
    ShiftTypeConfigServiceImpl shiftTypeConfigService;

    @Override
    public BaseService getBaseService() {
    return shiftTypeConfigService;
    }

    @Override
    public String getComment() {
    return "交接班表";
    }

    @ApiOperation(value = "查询排班班次", notes = "查询排班班次")
    @PostMapping("/queryShiftTypeConfig")
    public JsonResult<List<ShiftTypeConfig>> queryShiftTypeConfig(@Valid @RequestBody ShiftTypeConfig shiftType)  {
        return shiftTypeConfigService.queryShiftTypeConfig(shiftType);
    }

    @ApiOperation(value = "新增排班班次", notes = "新增排班班次")
    @PostMapping("/saveShiftTypeConfig")
    public JsonResult saveShiftTypeConfig(@Valid @RequestBody ShiftTypeConfig shiftType)  {
        return shiftTypeConfigService.saveShiftTypeConfig(shiftType);
    }

    @ApiOperation(value = "修改排班班次", notes = "查询排班班次")
    @PostMapping("/updateShiftTypeConfig")
    public JsonResult updateShiftTypeConfig(@Valid @RequestBody List<ShiftTypeConfig> shiftTypeList)  {
        return shiftTypeConfigService.updateShiftTypeConfig(shiftTypeList);
    }

    @ApiOperation(value = "删除排班班次", notes = "删除排班班次")
    @PostMapping("/removeShiftTypeConfig")
    public JsonResult removeShiftTypeConfig(@Valid @RequestBody ShiftTypeConfig shiftType)  {
        return shiftTypeConfigService.removeShiftTypeConfig(shiftType);
    }
}

