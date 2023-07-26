
package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.annotation.MethodDefine;
import com.redxun.common.annotation.ParamDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.constant.HttpMethodConstants;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.monitor.core.entity.UserRole;
import com.redxun.monitor.core.service.UserRoleServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okhttp3.RequestBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/monitor/core/userRole")
@Api(tags = "w_user_role")
@ClassDefine(title = "w_user_role", alias = "UserRoleController", path = "/monitor/core/userRole", packages = "core", packageName = "子系统名称")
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


    /**
     * @param token
     * @return com.redxun.common.base.entity.JsonResult
     * @Description: 获取用户信息和广场列表
     * @author cgd
     * @date 2023/7/22 2:58 PM
     */
    @MethodDefine(title = "获取用户信息和广场列表", path = "/getUserInfoByToken", method = HttpMethodConstants.POST,
            params = {@ParamDefine(title = "用户token", varName = "token")})
    @ApiOperation(value = "获取用户信息和广场列表", notes = "获取用户信息和广场列表")
    @PostMapping(value = "/getUserInfoByToken")
    public JsonResult queryByType(@RequestHeader String token) {
        JsonResult jsonResult = JsonResult.getSuccessResult("返回数据成功!");
        try {
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .build();
            MediaType mediaType = MediaType.parse("application/json");
            RequestBody body = RequestBody.create(mediaType, "");
            Request request = new Request.Builder()
                    .url("http://wzt.wanda.cn/api/api-user/user/org/osUser/getLoginUserAndMenu")
                    .method("GET", body)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", "Bearer a6f732c7-9039-4480-9baa-deded257127d")
                    .build();
            Response response = client.newCall(request).execute();

            System.out.println(response);
        } catch (Exception ex) {
            jsonResult.setSuccess(false);
            logger.error(ExceptionUtil.getExceptionMessage(ex));
            jsonResult.setMessage(ExceptionUtil.getExceptionMessage(ex));
        }
        return jsonResult;
    }

}

