package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.annotation.MethodDefine;
import com.redxun.common.annotation.ParamDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.constant.HttpMethodConstants;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.core.feign.SystemLogFeignClient;
import com.redxun.monitor.core.entity.UserRole;
import com.redxun.monitor.core.service.UserRoleServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/monitor/core/userRole")
@Api(tags = "w_user_role")
@ClassDefine(title = "w_user_role", alias = "UserRoleController", path = "/monitor/core/userRole", packages = "core", packageName = "子系统名称")
public class UserRoleController extends BaseController<UserRole> {

    @Autowired
    UserRoleServiceImpl userRoleService;

    @Autowired
    SystemLogFeignClient systemLogFeignClient;


    @Override
    public BaseService getBaseService() {
        return userRoleService;
    }

    @Override
    public String getComment() {
        return "w_user_role";
    }


    /**
     * @param Authorization
     * @return com.redxun.common.base.entity.JsonResult
     * @Description: 获取用户信息和广场列表
     * @author cgd
     * @date 2023/7/22 2:58 PM
     */
    @MethodDefine(title = "获取用户信息和广场列表", path = "/getUserInfoByToken", method = HttpMethodConstants.POST,
            params = {@ParamDefine(title = "用户token", varName = "token")})
    @ApiOperation(value = "获取用户信息和广场列表", notes = "获取用户信息和广场列表")
    @PostMapping(value = "/getUserInfoByToken")
    public JsonResult queryByType(@RequestHeader String Authorization) {
        JsonResult jsonResult = JsonResult.getSuccessResult("返回数据成功!");
        try {
            jsonResult = userRoleService.getUserInfoByToken(Authorization);
        } catch (Exception ex) {
            jsonResult.setSuccess(false);
            logger.error(ExceptionUtil.getExceptionMessage(ex));
            jsonResult.setMessage(ExceptionUtil.getExceptionMessage(ex));
        }
        return jsonResult;
    }


    /**
     * @param Authorization
     * @return com.redxun.common.base.entity.JsonResult
     * @Description: 获取用户信息和广场列表
     * @author cgd
     * @date 2023/7/22 2:58 PM
     */
    @MethodDefine(title = "获取用户信息和广场列表", path = "/getUserInfoByToken", method = HttpMethodConstants.POST,
            params = {@ParamDefine(title = "用户token", varName = "token")})
    @ApiOperation(value = "获取用户信息和广场列表", notes = "获取用户信息和广场列表")
    @PostMapping(value = "/getMenuList")
    public JsonResult getMenuList(@RequestHeader String Authorization,String projectId) {
        JsonResult jsonResult = JsonResult.getSuccessResult("返回数据成功!");
        try {
            jsonResult = userRoleService.getMenuList(Authorization,projectId);
        } catch (Exception ex) {
            jsonResult.setSuccess(false);
            logger.error(ExceptionUtil.getExceptionMessage(ex));
            jsonResult.setMessage(ExceptionUtil.getExceptionMessage(ex));
        }
        return jsonResult;
    }

}

