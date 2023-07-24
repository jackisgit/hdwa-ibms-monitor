package com.redxun.dict.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.annotation.MethodDefine;
import com.redxun.common.annotation.ParamDefine;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.base.search.QueryFilter;
import com.redxun.common.base.search.QueryFilterBuilder;
import com.redxun.common.base.search.SortParam;
import com.redxun.common.constant.HttpMethodConstants;
import com.redxun.controller.RestApiController;
import com.redxun.idempotence.IdempotenceRequired;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 组织用户相关外部API
 */
@Slf4j
@RestController
@RequestMapping("/dictApi/data")
@ClassDefine(title = "组织用户外部API", alias = "dictApiController",path = "/dictApi/data",packageName = "用户组织接口")
public class DictApiController implements RestApiController {


    @MethodDefine(title="根据租户id获取用户列表",path = "/getUsers",method = HttpMethodConstants.POST,
            params = {@ParamDefine(title = "查询数据",varName = "queryData")})
    @IdempotenceRequired
    @PostMapping("/getUsers")
    public JsonResult getUsers(@RequestBody QueryData quexryData){
        try {
            JsonResult jsonResult= JsonPageResult.getSuccess("返回数据成功!");
            return  jsonResult;
        } catch (Exception e) {
            e.printStackTrace();
            return JsonResult.getFailResult("获取数据失败!");
        }
    }


    @MethodDefine(title="根据租户id获取用户组列表",path = "/getGroups",method = HttpMethodConstants.POST,
            params = {@ParamDefine(title = "查询数据",varName = "queryData")})
    @IdempotenceRequired
    @PostMapping("/list")
    public JsonPageResult getGroups(@RequestBody QueryData queryData){
        try {
            JsonPageResult jsonResult = JsonPageResult.getSuccess("返回数据成功!");
            QueryFilter filter= QueryFilterBuilder.createQueryFilter(queryData);
            filter.addSortParam(new SortParam("create_time_","desc"));
            return  jsonResult;
        } catch (Exception e) {
            e.printStackTrace();
            return JsonPageResult.getFail("获取数据失败!");
        }
    }


}
