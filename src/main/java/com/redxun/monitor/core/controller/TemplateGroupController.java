
package com.redxun.monitor.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.entity.TemplateGroup;
import com.redxun.monitor.core.service.TemplateGroupServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/monitor/core/templateGroup")
@Api(tags = "数据分析-模版分组")
@ClassDefine(title = "数据分析-模版分组", alias = "TemplateGroupController", path = "/monitor/core/templateGroup", packages = "core", packageName = "子系统名称")
public class TemplateGroupController extends BaseController<TemplateGroup> {

    @Autowired
    private TemplateGroupServiceImpl templateGroupService;


    @Override
    public BaseService getBaseService() {
        return templateGroupService;
    }

    @Override
    public String getComment() {
        return "数据分析-模版分组";
    }

    @ApiOperation(value = "查询分组列表", notes = "查询分组列表")
    @GetMapping("/list")
    public JsonResult<?> list(@RequestParam String projectId) {
        return new JsonResult<>().setData(templateGroupService.list(new QueryWrapper<TemplateGroup>()
                .lambda()
                .select(TemplateGroup::getId, TemplateGroup::getName)
                .and(wrapper -> wrapper
                        .eq(TemplateGroup::getProjectId, "0")
                        .or()
                        .eq(TemplateGroup::getProjectId, projectId)
                )
                .orderByAsc(TemplateGroup::getSort)
        ));
    }

    @ApiOperation(value = "新增分组", notes = "新增分组")
    @PostMapping("/add")
    public JsonResult<?> add(@RequestBody TemplateGroup templateGroup) {
        return templateGroupService.addGroup(templateGroup);
    }


    @ApiOperation(value = "修改分组", notes = "修改分组")
    @PostMapping("/update")
    public JsonResult<?> update(@RequestBody TemplateGroup templateGroup) {
        return templateGroupService.updateGroup(templateGroup);
    }

    @ApiOperation(value = "删除分组", notes = "删除分组")
    @PostMapping("/delete")
    public JsonResult<?> delete(@RequestBody TemplateGroup templateGroup) {
        return templateGroupService.deleteGroup(templateGroup);
    }


}

