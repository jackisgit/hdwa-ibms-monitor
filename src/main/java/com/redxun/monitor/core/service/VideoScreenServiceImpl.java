
package com.redxun.monitor.core.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.tool.IdGenerator;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.core.entity.VideoScreen;
import com.redxun.monitor.core.mapper.VideoScreenMapper;
import com.redxun.monitor.core.model.StaticFileModel;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;

/**
* [W_video_screen]业务服务类
*/
@Service
public class VideoScreenServiceImpl extends SuperServiceImpl<VideoScreenMapper, VideoScreen> implements BaseService<VideoScreen> {

    @Resource
    private VideoScreenMapper videoScreenMapper;

    @Override
    public BaseDao<VideoScreen> getRepository() {
        return videoScreenMapper;
    }

    public JsonResult<VideoScreen> queryPatrolMode(JSONObject requestParam) {
        String projectId = String.valueOf(requestParam.get("projectId"));
        String dictType = String.valueOf(requestParam.get("dictType"));
        Assert.notEmpty(String.valueOf(projectId), "projectId不能为空");
        Assert.notEmpty(String.valueOf(dictType), "dictType不能为空");
        QueryWrapper<VideoScreen> queryWrapper = new QueryWrapper();
        queryWrapper.eq("PROJECT_ID_",projectId);
        queryWrapper.eq("TYPE_",dictType);
        List<VideoScreen> videoScreen = getBaseMapper().selectList(queryWrapper);
        return  JsonResult.Success().setData(videoScreen);
    }


    public JsonResult savePatrolMode(VideoScreen requestParam) {
        try {
            videoScreenMapper.insert(requestParam);
        }catch (Exception e){
            return JsonResult.getFailResult("保存模式失败"+e.getMessage());
        }
        return JsonResult.Success("保存模式成功");
    }

    public JsonResult updatePatrolMode(VideoScreen requestParam) {
        try {
            videoScreenMapper.updateById(requestParam);
        }catch (Exception e){
            return JsonResult.getFailResult("修改模式失败"+e.getMessage());
        }
        return JsonResult.Success("修改模式成功");
    }
}
