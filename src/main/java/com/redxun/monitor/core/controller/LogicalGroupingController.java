package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.annotation.MethodDefine;
import com.redxun.common.annotation.ParamDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.constant.HttpMethodConstants;
import com.redxun.monitor.core.dto.LogicalGroupingDTO;
import com.redxun.monitor.core.entity.LogicalGrouping;
import com.redxun.monitor.core.model.StaticFileModel;
import com.redxun.monitor.core.service.LogicalGroupingServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Liurs
 * @version 1.0
 * @description: 逻辑编组
 * @date 2023/7/27 11:08
 */
@Slf4j
@RestController
@RequestMapping("/monitor/core/logicalGrouping")
@Api(tags = "逻辑编组")
@ClassDefine(title = "逻辑编组",alias = "LogicalGroupingController",path = "/monitor/core/logicalGrouping",packages = "core",packageName = "子系统名称")
public class LogicalGroupingController extends BaseController<LogicalGrouping> {

    @Autowired
    LogicalGroupingServiceImpl logicalGroupingService;


    @Override
    public BaseService getBaseService() {
        return logicalGroupingService;
    }

    @Override
    public String getComment() {
    return "自定义对象类下的对象组";
    }


    /**
     * 查询专业-系统类型-逻辑编组
     *
     * @param queryData 查询调剂
     * @return
     */
    @MethodDefine(
            title = "查询逻辑编组",
            path = "/queryLogicalGrouping",
            method = HttpMethodConstants.POST,
            params = {@ParamDefine(
                    title = "查询条件",
                    varName = "queryData"
            )}
    )
    @ApiOperation(
            value = "查询逻辑编组",
            notes = "根据条件查询查询逻辑编组"
    )
    @PostMapping("/queryLogicalGrouping")
    public JsonResult<List<LogicalGroupingDTO>> queryLogicalGrouping(@RequestBody LogicalGroupingDTO queryData){
        return logicalGroupingService.queryLogicalGrouping(queryData);
    }

    /**
     * 查询专业-系统类型-逻辑编组-未编组设备
     *
     * @param queryData 查询未编组设备
     * @return
     */
    @PostMapping("/queryUngroupedDevices")
    public JsonPageResult queryUngroupedDevices(@RequestBody LogicalGroupingDTO queryData) throws Exception {
        return logicalGroupingService.queryUngroupedDevices(queryData);
    }
    /**
     * 保存专业-系统类型-逻辑编组-设备类型-设备分组
     *
     * @param queryData 保存设备分组
     * @return
     */
    @MethodDefine(
            title = "保存逻辑编组",
            path = "/saveLogicalGrouping",
            method = HttpMethodConstants.POST,
            params = {@ParamDefine(
                    title = "查询条件",
                    varName = "queryData"
            )}
    )
    @ApiOperation(
            value = "保存逻辑编组",
            notes = "根据条件查询查询逻辑编组"
    )
    @PostMapping("/saveLogicalGrouping")
    public JsonResult saveLogicalGrouping(@RequestBody LogicalGroupingDTO queryData) throws Exception {

        return logicalGroupingService.saveLogicalGrouping(queryData);
    }
    @MethodDefine(
            title = "删除逻辑编组",
            path = "/deleteLogicalGrouping",
            method = HttpMethodConstants.POST,
            params = {@ParamDefine(
                    title = "条件",
                    varName = "queryData"
            )}
    )
    @ApiOperation(
            value = "删除逻辑编组",
            notes = "根据条件删除逻辑编组"
    )
    @PostMapping("/deleteLogicalGrouping")
    public JsonResult deleteLogicalGrouping(@RequestBody LogicalGroupingDTO queryData) throws Exception {

        return logicalGroupingService.deleteLogicalGrouping(queryData);
    }


    @MethodDefine(
            title = "修改逻辑编组",
            path = "/updateLogicalGrouping",
            method = HttpMethodConstants.POST,
            params = {@ParamDefine(
                    title = "条件",
                    varName = "queryData"
            )}
    )
    @ApiOperation(
            value = "修改逻辑编组",
            notes = "根据条件修改逻辑编组"
    )
    @PostMapping("/updateLogicalGrouping")
    public JsonResult updateLogicalGrouping(@RequestBody List<LogicalGroupingDTO> queryData) throws Exception {

        return logicalGroupingService.updateLogicalGroupId(queryData);
    }

}


