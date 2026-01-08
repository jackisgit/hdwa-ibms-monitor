
package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.entity.SpreadsheetGroup;
import com.redxun.monitor.core.service.SpreadsheetGroupServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/monitor/core/spreadsheetGroup")
@Api(tags = "合规报表-报表分组")
@ClassDefine(title = "合规报表-报表分组", alias = "SpreadsheetGroupController", path = "/monitor/core/spreadsheetGroup", packages = "core", packageName = "合规报表-报表分组")
public class SpreadsheetGroupController extends BaseController<SpreadsheetGroup> {

    @Autowired
    private SpreadsheetGroupServiceImpl spreadsheetGroupService;


    @Override
    public BaseService getBaseService() {
        return spreadsheetGroupService;
    }

    @Override
    public String getComment() {
        return "合规报表-报表分组";
    }


    @ApiOperation(value = "新增分组", notes = "新增分组")
    @PostMapping("/add")
    public JsonResult<?> add(@RequestBody SpreadsheetGroup spreadsheetGroup) {
        return spreadsheetGroupService.add(spreadsheetGroup);
    }

    @ApiOperation(value = "修改分组", notes = "修改分组")
    @PostMapping("/update")
    public JsonResult<?> update(@RequestBody SpreadsheetGroup spreadsheetGroup) {
        return spreadsheetGroupService.updateGroup(spreadsheetGroup);
    }

    @ApiOperation(value = "删除分组", notes = "删除分组")
    @GetMapping("/delete")
    public JsonResult<?> delete(@RequestParam String id) {
        return spreadsheetGroupService.delete(id);
    }

    @ApiOperation(value = "查询分组", notes = "查询分组")
    @GetMapping("/list")
    public JsonResult<?> query(@RequestParam String projectId) {
        return spreadsheetGroupService.list(projectId);
    }

}

