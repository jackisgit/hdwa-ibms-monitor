package com.redxun.monitor.core.controller;

import com.alibaba.fastjson.JSONObject;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.monitor.core.dto.VideoScreenDTO;
import com.redxun.monitor.core.entity.VideoScreen;
import com.redxun.monitor.core.service.VideoScreenServiceImpl;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/monitor/core/videoScreen")
@Api(tags = "W_video_screen")
@ClassDefine(title = "W_video_screen",alias = "VideoScreenController",path = "/monitor/core/videoScreen",packages = "core",packageName = "子系统名称")
public class VideoScreenController extends BaseController<VideoScreen> {

    @Autowired
    VideoScreenServiceImpl videoScreenService;


    @Override
    public BaseService getBaseService() {
    return videoScreenService;
    }

    @Override
    public String getComment() {
        return "W_video_screen";
    }

    /**
     * 查询轮询模式接口
     *
     * @param requestParam
     * @return
     */
    @ApiOperation(value = "查询轮询模式", notes = "查询轮询模式")
    @PostMapping("/queryPatrolMode")
    public JsonResult<VideoScreen> queryPatrolMode(@RequestBody JSONObject requestParam) {
        return videoScreenService.queryPatrolMode(requestParam);
    }

    /**
     * 新增轮询模式接口
     *
     * @param requestParam
     * @return
     */
    @ApiOperation(value = "新增轮询模式", notes = "新增轮询模式")
    @PostMapping("/savePatrolMode")
    public JsonResult savePatrolMode(@RequestBody VideoScreen requestParam) {
        return videoScreenService.savePatrolMode(requestParam);
    }


    /**
     * 修改轮询模式接口
     *
     * @param requestParam
     * @return
     */
    @ApiOperation(value = "修改轮询模式", notes = "修改轮询模式")
    @PostMapping("/updatePatrolMode")
    public JsonResult updatePatrolMode(@RequestBody VideoScreen requestParam) {
        return videoScreenService.updatePatrolMode(requestParam);
    }


    /**
     * 删除轮询模式接口
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "删除轮询模式", notes = "删除轮询模式")
    @PostMapping("/removePatrolMode/{id}")
    public JsonResult removePatrolMode(@PathVariable("id") String id) {
        return videoScreenService.removePatrolMode(id);
    }


    /**
     * 预案切换
     * @param requestParam
     * @return
     */
    @ApiOperation(value = "预案切换", notes = "预案切换")
    @PostMapping("/planSwitch")
    public JsonResult removePatrolMode(@RequestBody VideoScreenDTO requestParam) {
        return videoScreenService.planSwitch(requestParam);
    }


    /**
     * 画面选择
     * @param requestParam
     * @return
     */
    @ApiOperation(value = "画面选择", notes = "画面选择")
    @PostMapping("/ScreenSelection")
    public JsonResult ScreenSelection( @RequestBody VideoScreenDTO requestParam) {
        return videoScreenService.ScreenSelection(requestParam);
    }

    /**
     * 开始轮巡计划
     * @param requestParam
     * @return
     */
    @ApiOperation(value = "开始轮巡计划", notes = "开始轮巡计划")
    @PostMapping("/startWindowPolling")
    public JsonResult startWindowPolling(@Valid @RequestBody VideoScreen requestParam) {
       return videoScreenService.startWindowPolling(requestParam);
    }

    /**
     * 结束轮巡计划
     * @param requestParam
     * @return
     */
    @ApiOperation(value = "结束轮巡计划", notes = "结束轮巡计划")
    @PostMapping("/endWindowPolling")
    public JsonResult endWindowPolling(@Valid @RequestBody VideoScreen requestParam) {
        return videoScreenService.endWindowByScreenWall(requestParam);
    }

    /**
     * 保存预设布局、对应窗口、摄像头信息
     *
     * @param requestParam
     * @return
     */
    @ApiOperation(value = "新增相机预设布局", notes = "新增相机预设布局")
    @PostMapping("/editCameraPlan")
    public JsonResult editCameraPlan(@RequestBody VideoScreen requestParam) {
        return videoScreenService.editCameraPlan(requestParam);
    }

    /**
     * 查询预设布局、对应窗口、摄像头信息
     * @param requestParam
     * @return
     */
    @ApiOperation(value = "查询相机预设布局", notes = "查询相机预设布局")
    @PostMapping("/queryCameraPlan")
    public JsonResult<VideoScreen> queryCameraPlan(@RequestBody JSONObject requestParam) {
        return videoScreenService.queryCameraPlan(requestParam);
    }


}



