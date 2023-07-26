
package com.redxun.monitor.core.controller;

import com.redxun.common.base.db.BaseService;
import com.redxun.monitor.core.entity.UserRole;
import com.redxun.monitor.core.service.UserRoleServiceImpl;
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
@RequestMapping("/monitor/core/userRole")
@Api(tags = "w_user_role")
@ClassDefine(title = "w_user_role",alias = "UserRoleController",path = "/monitor/core/userRole",packages = "core",packageName = "子系统名称")
public class UserRoleController extends BaseController<UserRole> {

@Autowired
UserRoleServiceImpl userRoleService;


@Override
public BaseService getBaseService() {
return userRoleService;
}

@Override
public String getComment() {
return "w_user_role";
}

}

