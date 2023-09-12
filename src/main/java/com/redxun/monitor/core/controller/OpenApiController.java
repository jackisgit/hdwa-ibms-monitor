package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Liurs
 * @version 1.0
 * @description: 提供边端接口
 * @date 2023/09/11 11:08
 */
@Slf4j
@RestController
@RequestMapping("/monitor/core/openApi")
@Api(tags = "开放接口")
@ClassDefine(title = "开放接口",alias = "OpenApiController",path = "/monitor/core/openApi",packages = "core",packageName = "开放接口")
public class OpenApiController {

}
