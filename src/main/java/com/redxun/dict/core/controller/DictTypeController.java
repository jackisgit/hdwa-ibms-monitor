
package com.redxun.dict.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.dict.core.entity.DictType;
import com.redxun.dict.core.service.DictTypeServiceImpl;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.tool.StringUtils;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Arrays;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/dict/core/dictType")
@Api(tags = "字典类型")
@ClassDefine(title = "字典类型",alias = "DictTypeController",path = "/dict/core/dictType",packages = "core",packageName = "子系统名称")
public class DictTypeController extends BaseController<DictType> {

@Autowired
DictTypeServiceImpl dictTypeService;


@Override
public BaseService getBaseService() {
return dictTypeService;
}

@Override
public String getComment() {
return "字典类型";
}

}

