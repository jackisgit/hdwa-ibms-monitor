
package com.redxun.monitor.core.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.api.config.annotation.NacosValue;
import com.hdwa.core.util.beanUtil.BeanUtils;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.annotation.MethodDefine;
import com.redxun.common.annotation.ParamDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.constant.HttpMethodConstants;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.monitor.core.entity.UserRole;
import com.redxun.monitor.core.service.UserRoleServiceImpl;
import com.redxun.monitor.core.vo.ProjectInfoVo;
import com.redxun.monitor.core.vo.UserInfoVo;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okhttp3.RequestBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/monitor/core/userRole")
@Api(tags = "w_user_role")
@ClassDefine(title = "w_user_role", alias = "UserRoleController", path = "/monitor/core/userRole", packages = "core", packageName = "子系统名称")
public class UserRoleController extends BaseController<UserRole> {

    @Autowired
    UserRoleServiceImpl userRoleService;

    @NacosValue(value = "${url.getLoginUserAndMenu}", autoRefreshed = true)
    private String getLoginUserAndMenuUrl;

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
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .build();
            MediaType mediaType = MediaType.parse("application/json");
            Request request = new Request.Builder()
                    .url(getLoginUserAndMenuUrl)
                    .get()
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", Authorization)
                    .build();
            Response response = client.newCall(request).execute();
            if (response.isSuccessful()) {
                Map result = new HashMap<>();
                JSONObject userData = JSON.parseObject(response.body().string()).getJSONObject("data").getJSONObject("user");
                UserInfoVo userInfoVo = JSONObject.parseObject(userData.toJSONString(),UserInfoVo.class);
                result.put("user", userInfoVo);
                //根据用户id查询对应的广场
                List<ProjectInfoVo> projectList = userRoleService.getProjectByUserId(userInfoVo.getUserId());
                result.put("projectList", projectList);
                jsonResult.setData(result);
            }
        } catch (Exception ex) {
            jsonResult.setSuccess(false);
            logger.error(ExceptionUtil.getExceptionMessage(ex));
            jsonResult.setMessage(ExceptionUtil.getExceptionMessage(ex));
        }
        return jsonResult;
    }

}

