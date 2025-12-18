
package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.entity.SpreadsheetInfo;
import com.redxun.monitor.core.service.SpreadsheetInfoServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/monitor/core/spreadsheetInfo")
@Api(tags = "合规报表-报表信息")
@ClassDefine(title = "合规报表-报表信息", alias = "SpreadsheetInfoController", path = "/monitor/core/spreadsheetInfo", packages = "core", packageName = "合规报表-报表信息")
public class SpreadsheetInfoController extends BaseController<SpreadsheetInfo> {

    @Autowired
    private SpreadsheetInfoServiceImpl spreadsheetInfoService;


    @Override
    public BaseService getBaseService() {
        return spreadsheetInfoService;
    }

    @Override
    public String getComment() {
        return "合规报表-报表信息";
    }

    @ApiOperation(value = "查询对象列表", notes = "查询设备列表")
    @PostMapping("/queryObjectListByFloor")
    public JsonResult<?> queryObjectListByFloor(@RequestBody Map<String, String> params) {
        return spreadsheetInfoService.queryObjectListByFloor(params);
    }

    @ApiOperation(value = "添加报表", notes = "添加模版")
    @PostMapping("/add")
    public JsonResult<?> add(@RequestBody SpreadsheetInfo spreadsheetInfo) {
        return spreadsheetInfoService.add(spreadsheetInfo);
    }

    @ApiOperation(value = "修改报表", notes = "修改报表")
    @PostMapping("/update")
    public JsonResult<?> update(@RequestBody SpreadsheetInfo spreadsheetInfo) {
        return spreadsheetInfoService.updateSpreadsheetInfo(spreadsheetInfo);
    }

    @ApiOperation(value = "删除报表", notes = "删除报表")
    @GetMapping("/delete")
    public JsonResult<?> delete(String id) {
        return spreadsheetInfoService.delete(id);
    }

}

