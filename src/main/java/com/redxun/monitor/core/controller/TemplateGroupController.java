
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

    @ApiOperation(value = "新增或修改分组", notes = "新增或修改分组")
    @PostMapping("/add")
    public JsonResult<?> addOrUpdate(@RequestBody TemplateGroup templateGroup) {
        //查询最大排序号
        TemplateGroup maxSort = templateGroupService.getOne(new QueryWrapper<TemplateGroup>().
                lambda()
                .and(wrapper -> wrapper
                        .eq(TemplateGroup::getProjectId, "0")
                        .or()
                        .eq(TemplateGroup::getProjectId, templateGroup.getProjectId())
                )
                .orderByDesc(TemplateGroup::getSort).last("limit 1"));
        templateGroup.setSort(maxSort == null ? 1 : maxSort.getSort() + 1);
        return new JsonResult<>().setData(templateGroupService.saveOrUpdate(templateGroup));
    }


    @ApiOperation(value = "新增或修改分组", notes = "新增或修改分组")
    @PostMapping("/update")
    public JsonResult<?> update(@RequestBody TemplateGroup templateGroup) {
        if (templateGroup.getId() != null) {
            TemplateGroup serviceOne = templateGroupService.getOne(new QueryWrapper<TemplateGroup>().lambda().eq(TemplateGroup::getId, templateGroup.getId()));
            if (!serviceOne.getProjectId().equals(templateGroup.getProjectId())) {
                return JsonResult.getErrorResult("只能修改本项目分组");
            }
        }
        return new JsonResult<>().setData(templateGroupService.saveOrUpdate(templateGroup));
    }


}

