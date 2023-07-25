
package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.monitor.core.entity.LogicalObjectInfo;
import com.redxun.monitor.core.service.LogicalObjectInfoServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@Slf4j
@RestController
@RequestMapping("/monitor/core/logicalObject")
@Api(tags = "逻辑编组对象表")
@ClassDefine(title = "逻辑编组对象表",alias = "logicalObjectController",path = "/monitor/core/logicalObject",packages = "core",packageName = "子系统名称")
public class LogicalObjectInfoController extends BaseController<LogicalObjectInfo> {

    @Autowired
    LogicalObjectInfoServiceImpl logicalObjectService;


@Override
public BaseService getBaseService() {
return logicalObjectService;
}

@Override
public String getComment() {
return "逻辑编组对象表";
}

}

