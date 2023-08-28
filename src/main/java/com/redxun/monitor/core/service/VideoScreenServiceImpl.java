
package com.redxun.monitor.core.service;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.monitor.config.KafkaHuidaProducer;
import com.redxun.monitor.core.dto.VideoScreenDTO;
import com.redxun.monitor.core.entity.VideoScreen;
import com.redxun.monitor.core.mapper.VideoScreenMapper;
import com.redxun.monitor.job.VideoWallJob;
import com.redxun.monitor.util.ConvertUtil;
import org.apache.commons.lang3.StringUtils;
import org.quartz.JobDataMap;
import org.quartz.ee.jmx.jboss.QuartzService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import javax.annotation.Resource;

import static com.hdwa.core.constant.GeneralDictionaryConstant.VIDEO_WALL_LAYOUT;

/**
* [W_video_screen]业务服务类
*/
@Service
public class VideoScreenServiceImpl extends SuperServiceImpl<VideoScreenMapper, VideoScreen> implements BaseService<VideoScreen> {

    private static Logger logger = LoggerFactory.getLogger(VideoScreenServiceImpl.class);


    @Resource
    private VideoScreenMapper videoScreenMapper;

    @Autowired
    private KafkaHuidaProducer kafkaProducer;

    @Autowired
    QuartzServiceImpl quartzService;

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

    public JsonResult removePatrolMode(String id) {
        try {
            videoScreenMapper.deleteById(id);
        }catch (Exception e){
            return JsonResult.getFailResult("删除模式失败"+e.getMessage());
        }
        return JsonResult.Success("删除模式成功");
    }

    public JsonResult planSwitch(VideoScreenDTO requestParam) {
        requestParam.setCode(1);
        JSONObject jsonObject = (JSONObject) JSONObject.toJSON(requestParam);
        kafkaProducer.send(jsonObject);
        return JsonResult.Success("预案切换成功");
    }

    public JsonResult ScreenSelection(VideoScreenDTO requestParam) {
        requestParam.setCode(2);
        JSONObject jsonObject = (JSONObject) JSONObject.toJSON(requestParam);
        kafkaProducer.send(jsonObject);
        return JsonResult.Success("画面切换成功");
    }

    public JsonResult startWindowPolling(VideoScreen requestParam) {
        String dictId = requestParam.getId();
        //获取巡视计划详情
        VideoScreen videoScreen = videoScreenMapper.selectById(dictId);
        JSONArray monitors = videoScreen.getMonitorData();
        //开始======= 增加取值首页->视频屏->大屏控制播放模式 单次：0 循环：1
        String model = videoScreen.getMode();
        //结束========
//        GeneralDictionaryDTO videoWallLayoutParam = new GeneralDictionaryDTO();
//        videoWallLayoutParam.setGroupCode(videoWallDTO.getGroupCode());
//        videoWallLayoutParam.setProjectId(videoWallDTO.getProjectId());
//        videoWallLayoutParam.setDictType(VIDEO_WALL_LAYOUT);
        for (Object object : monitors) {
            JSONObject monitor = (JSONObject) JSON.toJSON(object);
            //监视器有窗口才会执行
            if (monitor.getJSONArray("patrols").size() > 0) {
                JobDataMap jobDataMap = new JobDataMap();
                jobDataMap.put("dictId", videoScreen.getId());
                jobDataMap.put("projectId", videoScreen.getProjectId());
                jobDataMap.put("monitor", monitor);
                jobDataMap.put("model", model);
                jobDataMap.put("size", monitor.getJSONArray("patrols").size());
                JSONObject jsonObject = (JSONObject) JSON.toJSON(monitor.getJSONArray("patrols").get(0));
                jobDataMap.put("period", jsonObject.getInteger("period"));
                Date startTime = null;
                if (StringUtils.isNotEmpty(videoScreen.getStartTime())) {
                    startTime = ConvertUtil.StrFormat2Date(videoScreen.getStartTime(), "yyyy-MM-dd HH:mm:ss");
                }
                logger.info("定时任务参数：{}", JSONObject.toJSONString(jobDataMap));
                String jobName = videoScreen.getId() + "_" + monitor.getString("windowNum");
                //添加定时任务
                quartzService.addSingleJob(videoScreen.getMode(), startTime, 0, jobName, videoScreen.getId(), jobDataMap, VideoWallJob.class);
            }
        }
        VideoScreenDTO videoScreenDTO = new VideoScreenDTO();

        //===== TODO 修改轮询计划状态将状态修改为开始 0：开始 1：结束 增加轮训状态
        // TODO 开始轮询时不判断是否绑定视频屏,需要修改status的状态给到前端作显示判断,2023-01-08
        VideoScreen generalDictionary = new VideoScreen();
        generalDictionary.setId(dictId);
        generalDictionary.setStatus(0);
        videoScreenMapper.updateById(generalDictionary);
        //===== TODO 2023-01-8 ==========

        //切换预案
        videoScreenDTO.setCode(1);
        videoScreenDTO.setReservePlanId(requestParam.getLayout());
        JSONObject jsonObject = (JSONObject) JSONObject.toJSON(videoScreenDTO);
        kafkaProducer.send(jsonObject);
        return JsonResult.Success("开始轮询");

    }

    public JsonResult endWindowPolling(VideoScreenDTO requestParam) {
        return null;
    }
}
