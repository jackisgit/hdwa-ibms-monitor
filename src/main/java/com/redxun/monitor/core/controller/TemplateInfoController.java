
package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.TemplateAnalyseDataDTO;
import com.redxun.monitor.core.entity.TemplateInfo;
import com.redxun.monitor.core.service.TemplateInfoServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/monitor/core/templateInfo")
@Api(tags = "数据分析-模版信息")
@ClassDefine(title = "数据分析-模版信息", alias = "TemplateInfoController", path = "/monitor/core/templateInfo", packages = "core", packageName = "数据分析-模版信息")
public class TemplateInfoController extends BaseController<TemplateInfo> {

    @Autowired
    private TemplateInfoServiceImpl templateInfoService;


    @Override
    public BaseService getBaseService() {
        return templateInfoService;
    }

    @Override
    public String getComment() {
        return "数据分析-模版信息";
    }


    @ApiOperation(value = "添加模版", notes = "添加模版")
    @PostMapping("/addTemplate")
    public JsonResult<?> addTemplate(@RequestBody TemplateInfo templateInfo) {
        return new JsonResult<>().setData(templateInfoService.addTemplate(templateInfo));
    }

    @ApiOperation(value = "查询模版列表", notes = "查询模版列表")
    @PostMapping("/queryTemplateList")
    public JsonResult<?> queryTemplateList(@RequestBody TemplateInfo templateInfo) {
        return new JsonResult<>().setData(templateInfoService.queryTemplateList(templateInfo));
    }

    @ApiOperation(value = "查询模版详情", notes = "查询模版详情")
    @GetMapping("/queryTemplate")
    public JsonResult<?> queryTemplate(@RequestParam String id) {
        return new JsonResult<>().setData(templateInfoService.getById(id));
    }

    @ApiOperation(value = "查询模版分析参数", notes = "查询模版分析参数")
    @GetMapping("/queryTemplateAnalyseParams")
    public JsonResult<?> queryTemplateAnalyseParams(@RequestParam String id) {
        return new JsonResult<>().setData(templateInfoService.queryTemplateAnalyseParams(id));
    }

    @ApiOperation(value = "保存模版默认视图", notes = "保存模版默认视图")
    @PostMapping("/savaTemplateView")
    public JsonResult<?> savaTemplateView(@RequestBody TemplateInfo templateInfo) {
        return new JsonResult<>().setData(templateInfoService.savaTemplateView(templateInfo));
    }

    @ApiOperation(value = "查询分析数据", notes = "查询分析数据")
    @PostMapping("/queryTemplateAnalyseData")
    public JsonResult<?> queryTemplateAnalyseData(@RequestBody TemplateAnalyseDataDTO analyseDataDTO) {
        return new JsonResult<>().setData(templateInfoService.queryTemplateAnalyseData(analyseDataDTO));
    }

    @ApiOperation(value = "导出分析数据", notes = "导出分析数据")
    @PostMapping("/exportTemplateAnalyseData")
    public void exportAnalyseData(@RequestBody TemplateAnalyseDataDTO dto, HttpServletResponse response) throws Exception {
        templateInfoService.exportTemplateAnalyseData(dto, response);
    }


    @ApiOperation(value = "修改模版", notes = "修改模版")
    @PostMapping("/updateTemplate")
    public JsonResult<?> updateTemplate(@RequestBody TemplateInfo templateInfo) {
        return new JsonResult<>().setData(templateInfoService.updateTemplate(templateInfo));
    }

    @ApiOperation(value = "删除模版", notes = "删除模版")
    @GetMapping("/deleteTemplate")
    public JsonResult<?> deleteTemplate(@RequestParam String id) {
        return new JsonResult<>().setData(templateInfoService.deleteTemplate(id));
    }


    @ApiOperation(value = "查询模块设备树列表", notes = "查询模块设备树列表")
    @GetMapping("/queryModelEquipmentTreeList")
    public JsonResult<?> queryModelEquipmentTreeList(@RequestParam String projectId) {
        return new JsonResult<>().setData(templateInfoService.queryModelEquipmentTreeList(projectId));
    }

    @ApiOperation(value = "查询模块系统树列表", notes = "查询模块系统树列表")
    @GetMapping("/queryModelSystemTreeList")
    public JsonResult<?> queryModelSystemTreeList(@RequestParam String projectId) {
        return new JsonResult<>().setData(templateInfoService.queryModelSystemTreeList(projectId));
    }

    @ApiOperation(value = "查询对象列表", notes = "查询设备列表")
    @PostMapping("/queryObjectList")
    public JsonResult<?> queryEquipmentList(@RequestBody Map<String, String> params) {
        return new JsonResult<>().setData(templateInfoService.queryObjectList(params));
    }

    @ApiOperation(value = "查询对象点位列表", notes = "查询对象点位列表")
    @PostMapping("/queryPointList")
    public JsonResult<?> queryPointList(@RequestBody Map<String, String> params) {
        return new JsonResult<>().setData(templateInfoService.queryPointList(params));
    }


}

