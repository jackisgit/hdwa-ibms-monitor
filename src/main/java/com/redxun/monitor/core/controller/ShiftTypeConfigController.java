
package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.monitor.core.entity.ShiftTypeConfig;
import com.redxun.monitor.core.service.ShiftTypeConfigServiceImpl;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.tool.StringUtils;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/monitor/core/shiftTypeConfig")
@Api(tags = "交接班表")
@ClassDefine(title = "交接班表",alias = "ShiftTypeConfigController",path = "/monitor/core/shiftTypeConfig",packages = "core",packageName = "子系统名称")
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
    @PostMapping("queryShiftTypeConfig")
    public JsonResult<List<ShiftTypeConfig>> queryShiftTypeConfig(@Valid @RequestBody ShiftTypeConfig shiftType)  {
        return shiftTypeConfigService.queryShiftTypeConfig(shiftType);
    }
}

