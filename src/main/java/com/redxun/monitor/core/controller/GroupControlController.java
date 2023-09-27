package com.redxun.monitor.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.monitor.core.dto.GroupControlDTO;
import com.redxun.monitor.core.service.GroupControlServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Liurs
 * @version 1.0
 * @description: 空调末端群组控制(手自动状态)
 * @date 2023/09/19 16:48
 */
@Slf4j
@RestController
@RequestMapping("/monitor/core/group")
@Api(tags = "w_energy_quota_data")
@ClassDefine(title = "空调末端群组控制",alias = "GroupControlController",path = "/monitor/core/group",packages = "core",packageName = "子系统名称")
public class GroupControlController {

    @Autowired
    GroupControlServiceImpl groupControlService;

    @ApiOperation(value = "批量保存群组控制", notes = "批量保存群组控制")
    @PostMapping("/save")
    public JsonResult saveBatchGroupControl(@RequestBody GroupControlDTO groupControlDto) {
        return groupControlService.saveBatchGroupControl(groupControlDto);
    }

    @ApiOperation(value = "批量查询群组控制", notes = "批量查询群组控制")
    @PostMapping("/query")
    public JsonResult queryGroupControl(@RequestBody GroupControlDTO groupControlDto) {
        return groupControlService.queryGroupControl(groupControlDto);
    }


    @ApiOperation(value = "批量保存楼层控制", notes = "批量保存楼层控制")
    @PostMapping("/saveFloorControl")
    public JsonResult saveBatchFloorControl(@RequestBody GroupControlDTO groupControlDto) {
        return groupControlService.saveBatchFloorControl(groupControlDto);
    }

    @ApiOperation(value = "批量查询楼层控制", notes = "批量查询楼层控制")
    @PostMapping("/queryFloorControl")
    public JsonResult queryFloorControl(@RequestBody GroupControlDTO groupControlDto) {
        return groupControlService.queryFloorControl(groupControlDto);
    }

}

