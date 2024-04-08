package com.redxun.monitor.core.controller;

import com.redxun.api.model.param.WeatherInterfaceDTO;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.entity.StaticFiles;
import com.redxun.monitor.core.model.StaticFileModel;
import com.redxun.monitor.core.service.StaticFilesServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * @author Liurs
 * @version 1.0
 * @description: 首页及全局功能
 * @date 2023/7/27 11:08
 */
@Slf4j
@RestController
@RequestMapping("/monitor/core/staticFiles")
@Api(tags = "首页及其他功能")
@ClassDefine(title = "首页及其他功能",alias = "staticFilesController",path = "/monitor/core/staticFiles",packages = "core",packageName = "子系统名称")
public class HomePageController extends BaseController<StaticFiles> {

    @Autowired
    StaticFilesServiceImpl staticFilesService;


    @Override
    public BaseService getBaseService() {
    return staticFilesService;
    }

    @Override
    public String getComment() {
    return "首页及其他功能";
    }


    /**
     * 查询子系统嵌套url
     *
     * @param projectId 项目ID
     * @return
     */
    @ApiOperation(value = "子系统嵌套", notes = "子系统嵌套")
    @GetMapping("/querySubsystemUrl")
    public JsonResult<StaticFileModel> querySubsystemUrl(@RequestParam String projectId) {
        return staticFilesService.querySubsystemUrl(projectId);
    }

    /**
     * 查询项目信息
     *
     * @param projectId 项目ID
     * @return
     */
    @ApiOperation(value = "获取项目信息", notes = "获取项目信息")
    @PostMapping("/queryProjectInfo")
    public JsonResult queryProjectInfo(@RequestBody List<String> projectId) {
        return staticFilesService.queryProjectInfo(projectId);
    }

    /**
     * 查询工程信息化
     *
     * @param projectId
     * @return
     */
    @ApiOperation(value = "查询工程信息化", tags = {"工程信息"}, notes = "接口描述")
    @PostMapping("/queryEngineInfo")
    public JsonResult queryEngineInfo(@RequestParam String projectId) {
        return staticFilesService.queryEngineInfo(projectId);
    }

    /**
     * 查询天气信息
     *
     * @param param
     * @return
     */
    @ApiOperation(value = "查询天气信息", tags = {"查询天气信息"}, notes = "查询天气信息")
    @PostMapping("/queryWeather")
    public JsonResult queryWeather(@RequestBody WeatherInterfaceDTO param) {
        return staticFilesService.queryWeather(param);
    }



    /**
     * 查询区间天气信息
     *
     * @param param
     * @return
     */
    @ApiOperation(value = "查询区间天气信息", tags = {"查询区间天气信息"}, notes = "查询区间天气信息")
    @PostMapping("/queryWeatherSection")
    public JsonResult queryWeatherSection(@RequestBody WeatherInterfaceDTO param) {
        return staticFilesService.queryWeatherSection(param);
    }

    /**
     * @description: 用于边端sdk验证权限
     * @return: String
     * @author Liurs
     * @date: 2023/11/29 8:52
     */
    @ApiOperation(value = "边端验证权限", tags = {"边端验证权限"}, notes = "用于边端sdk验证权限")
    @GetMapping("/checking")
    public String checking() {
        return "OK";
    }
}

