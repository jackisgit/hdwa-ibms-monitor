
package com.redxun.monitor.core.controller;

import com.alibaba.fastjson.JSONObject;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.annotation.MethodDefine;
import com.redxun.common.annotation.ParamDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.constant.HttpMethodConstants;
import com.redxun.monitor.core.entity.VideoScreen;
import com.redxun.monitor.core.model.StaticFileModel;
import com.redxun.monitor.core.service.VideoScreenServiceImpl;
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

    /**`
     * 查询轮询模式接口
     *
     * @param requestParam
     * @return
     */
    @PostMapping("/queryPatrolMode")
    public JsonResult<VideoScreen> queryPatrolMode(@RequestBody JSONObject requestParam) {
        return videoScreenService.queryPatrolMode(requestParam);
    }

    /**`
     * 新增轮询模式接口
     *
     * @param requestParam
     * @return
     */
    @PostMapping("/savePatrolMode")
    public JsonResult savePatrolMode(@RequestBody VideoScreen requestParam) {
        return videoScreenService.savePatrolMode(requestParam);
    }

    /**`
     * 修改轮询模式接口
     *
     * @param requestParam
     * @return
     */
    @PostMapping("/updatePatrolMode")
    public JsonResult updatePatrolMode(@RequestBody VideoScreen requestParam) {
        return videoScreenService.updatePatrolMode(requestParam);
    }


}



