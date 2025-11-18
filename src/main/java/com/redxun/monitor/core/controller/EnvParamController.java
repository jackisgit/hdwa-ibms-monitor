package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.entity.EnvParam;
import com.redxun.monitor.core.service.EnvParamServiceImpl;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 环境参数
 */
@RestController
@RequestMapping("/monitor/core/envParam")
@Api(tags = "环境参数")
@ClassDefine(title = "环境参数", alias = "EnvParamController", path = "/monitor/core/envParam", packages = "core", packageName = "环境配置")
public class EnvParamController {

    @Autowired
    private EnvParamServiceImpl envParamService;

    /**
     * 查询所有标准
     *
     * @return
     */
    @GetMapping("/queryList")
    public JsonResult<List<EnvParam>> queryList() {
        return JsonResult.Success().setData(envParamService.queryList());
    }

}
