package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.entity.StaticFiles;
import com.redxun.monitor.core.model.StaticFileModel;
import com.redxun.monitor.core.service.StaticFilesServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author Liurs
 * @version 1.0
 * @description: 静态文件
 * @date 2023/7/27 11:08
 */
@Slf4j
@RestController
@RequestMapping("/monitor/core/staticFiles")
@Api(tags = "系统图维护")
@ClassDefine(title = "系统图维护",alias = "staticFilesController",path = "/monitor/core/staticFiles",packages = "core",packageName = "子系统名称")
public class StaticFilesController extends BaseController<StaticFiles> {

    @Autowired
    StaticFilesServiceImpl staticFilesService;


    @Override
    public BaseService getBaseService() {
    return staticFilesService;
    }

    @Override
    public String getComment() {
    return "系统图维护";
    }

    /**
     * 查询背景图片及系统图接口
     *
     * @param projectId 项目ID
     * @param systemType
     * @param subSystemName 背景图传config
     * @return
     */
    @GetMapping("/queryStaticFile")
    public JsonResult<StaticFileModel> queryStaticFile(@RequestParam String projectId,
                                                       @RequestParam String systemType,
                                                       @RequestParam String subSystemName) {
        return staticFilesService.queryStaticFile(projectId, systemType, subSystemName);
    }

    /**
     * 查询子系统嵌套url
     *
     * @param projectId 项目ID
     * @return
     */
    @GetMapping("/querySubsystemUrl")
    public JsonResult<StaticFileModel> querySubsystemUrl(@RequestParam String projectId) {
        return staticFilesService.querySubsystemUrl(projectId);
    }
}

