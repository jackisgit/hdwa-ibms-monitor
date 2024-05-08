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
import com.redxun.core.kafka.KafkaHuidaProducer;
import com.redxun.monitor.core.dto.VideoScreenDTO;
import com.redxun.monitor.core.entity.VideoScreen;
import com.redxun.monitor.core.mapper.VideoScreenMapper;
import com.redxun.monitor.job.VideoWallJob;
import org.quartz.JobDataMap;
import org.quartz.SchedulerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import javax.annotation.Resource;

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


    /**
     * 视频墙发送topic
     */
    @Value("${spring.kafka.huida.producer.topics}")
    private String topicCloudMonitor;

    @Override
    public BaseDao<VideoScreen> getRepository() {
        return videoScreenMapper;
    }

    /***
     * 查询轮询模式
     * @param requestParam
     * @return
     */
    public JsonResult<VideoScreen> queryPatrolMode(JSONObject requestParam) {
        String projectId = String.valueOf(requestParam.get("projectId"));
        String dictType = String.valueOf(requestParam.get("dictType"));
        Assert.notEmpty(String.valueOf(projectId), "projectId不能为空");
        Assert.notEmpty(String.valueOf(dictType), "dictType不能为空");
        QueryWrapper<VideoScreen> queryWrapper = new QueryWrapper();
        queryWrapper.lambda().eq(VideoScreen::getProjectId, projectId)
                .eq(VideoScreen::getType, dictType);
        List<VideoScreen> videoScreen = getBaseMapper().selectList(queryWrapper);
        return  JsonResult.Success().setData(videoScreen);
    }

    /***
     * 保存轮询模式
     * @param requestParam
     * @return
     */
    public JsonResult savePatrolMode(VideoScreen requestParam) {
        try {
            videoScreenMapper.insert(requestParam);
        }catch (Exception e){
            return JsonResult.getFailResult("保存模式失败"+e.getMessage());
        }
        return JsonResult.Success("保存模式成功");
    }

    /***
     * 修改轮询模式
     * @param requestParam
     * @return
     */
    public JsonResult updatePatrolMode(VideoScreen requestParam) {
        try {
            videoScreenMapper.updateById(requestParam);
        }catch (Exception e){
            return JsonResult.getFailResult("修改模式失败"+e.getMessage());
        }
        return JsonResult.Success("修改模式成功");
    }

    /***
     * 删除轮询模式
     * @param id
     * @return
     */
    public JsonResult removePatrolMode(String id) {
        try {
            videoScreenMapper.deleteById(id);
        }catch (Exception e){
            return JsonResult.getFailResult("删除模式失败"+e.getMessage());
        }
        return JsonResult.Success("删除模式成功");
    }

    /***
     * 大屏预案切换（大屏控制）
     * @param requestParam
     * @return
     */
    public JsonResult planSwitch(VideoScreenDTO requestParam) {
        requestParam.setCode(1);
        Object jsonObject = JSONObject.toJSON(requestParam);
        kafkaProducer.send(topicCloudMonitor, jsonObject);
        String layout = requestParam.getReservePlanId();
        String projectId = requestParam.getProjectId();
        List<VideoScreen> videoScreenList = queryCameraPlanList(layout, projectId);
        for (VideoScreen videoScreen : videoScreenList){
            JSONArray monitorData = videoScreen.getMonitorData();
            if (!CollectionUtils.isEmpty(monitorData)){
                JSONObject data = (JSONObject)JSONObject.toJSON(monitorData.get(0));
                requestParam.setWindowNum(videoScreen.getName());
                requestParam.setObjectId(String.valueOf(data.get("id")));
                requestParam.setCode(2);
                ScreenSelection(requestParam);
            }
        }
        return JsonResult.Success("预案切换成功");
    }

    /***
     * 单个画面视频切换（大屏控制）
     * @param requestParam
     * @return
     */
    public JsonResult ScreenSelection(VideoScreenDTO requestParam) {
        requestParam.setCode(2);
        JSONObject jsonObject = (JSONObject) JSONObject.toJSON(requestParam);
        kafkaProducer.send(topicCloudMonitor, jsonObject);
        return JsonResult.Success("画面切换成功");
    }

    /***
     * 开始轮询（大屏控制）
     * @param requestParam
     * @return
     */
    public JsonResult startWindowPolling(VideoScreen requestParam) {
        String id = requestParam.getId();
        //获取巡视计划详情
        VideoScreen videoScreen = videoScreenMapper.selectById(id);
        JSONArray monitors = videoScreen.getMonitorData();
        //开始======= 增加取值首页->视频屏->大屏控制播放模式 单次：0 循环：1
        String model = videoScreen.getModel();
        for (Object object : monitors) {
            JSONObject monitor = (JSONObject) JSON.toJSON(object);
            //监视器有窗口才会执行
            if (monitor.getJSONArray("patrols").size() > 0) {
                JobDataMap jobDataMap = new JobDataMap();
                jobDataMap.put("id", videoScreen.getId());
                jobDataMap.put("projectId", videoScreen.getProjectId());
                jobDataMap.put("monitor", monitor);
                jobDataMap.put("model", model);
                jobDataMap.put("size", monitor.getJSONArray("patrols").size());
                JSONObject jsonObject = (JSONObject) JSON.toJSON(monitor.getJSONArray("patrols").get(0));
                jobDataMap.put("period", jsonObject.getInteger("period"));
                logger.info("定时任务参数：{}", JSONObject.toJSONString(jobDataMap));
                String jobName = videoScreen.getId() + "_" + monitor.getString("windowNum");
                //添加定时任务
                quartzService.addSingleJob(requestParam.getMode(), videoScreen.getStartTime(),  jobName, videoScreen.getId(), jobDataMap, VideoWallJob.class);
            }
        }
        //=====  修改轮询计划状态将状态修改为开始 0：开始 1：结束 增加轮训状态
        //开始轮询时不判断是否绑定视频屏,需要修改status的状态给到前端作显示判断,2023-01-08
        requestParam.setStatus(0);
        videoScreenMapper.updateById(requestParam);
        //切换预案
        VideoScreenDTO videoScreenDTO = new VideoScreenDTO();
        videoScreenDTO.setCode(1);
        videoScreenDTO.setReservePlanId(videoScreen.getLayout());
        videoScreenDTO.setProjectId(videoScreen.getProjectId());
        JSONObject jsonObject = (JSONObject) JSONObject.toJSON(videoScreenDTO);
        kafkaProducer.send(topicCloudMonitor, jsonObject);
        return JsonResult.Success("开始轮询");
    }

    /***
     * 结束轮询（大屏控制）
     * @param requestParam
     * @return
     */
    public JsonResult endWindowByScreenWall(VideoScreen requestParam) {
        VideoScreen videoScreen = videoScreenMapper.selectById(requestParam.getId());
        if (videoScreen != null) {
            Integer status = videoScreen.getStatus();
            if (status == 0) {
                //1.将任务停止 2.修改状态
                endWindowPolling(requestParam);
            }
        }
        return JsonResult.Success("停止轮询");
    }

    /**
     * 结束视频墙播放（大屏控制）
     *
     * @param videoScreen
     * @throws Exception
     */
    public void endWindowPolling(VideoScreen videoScreen) {
        try {
            quartzService.deleteJobByJobGroupNames(videoScreen.getId());
        } catch (SchedulerException e) {
            e.printStackTrace();
        }
        videoScreen.setStatus(1);
        videoScreenMapper.updateById(videoScreen);
    }

    /***
     * 根据布局ID查询所有窗口预案
     * @param layout
     * @param projectId
     * @return
     */
    public List<VideoScreen> queryCameraPlanList(String layout, String projectId) {
        QueryWrapper<VideoScreen> queryWrapper = new QueryWrapper();
        queryWrapper.lambda().eq(VideoScreen::getLayout, layout);
        queryWrapper.lambda().eq(VideoScreen::getProjectId, projectId);
        queryWrapper.lambda().eq(VideoScreen::getType, "cameraPlan");
        List<VideoScreen> videoScreenList = getBaseMapper().selectList(queryWrapper);
        return  videoScreenList;
    }

    /***
     * 根据项目ID、cameraPlan、窗口编号、布局查询窗口
     * @param requestParam
     * @return
     */
    public JsonResult<VideoScreen> queryCameraPlan(JSONObject requestParam) {
        String projectId = String.valueOf(requestParam.get("projectId"));
        String type = String.valueOf(requestParam.get("type"));
        String name = String.valueOf(requestParam.get("name"));
        String layout = String.valueOf(requestParam.get("layout"));
        Assert.notEmpty(String.valueOf(projectId), "projectId不能为空");
        Assert.notEmpty(String.valueOf(type), "type不能为空");
        Assert.notEmpty(String.valueOf(name), "code不能为空");
        Assert.notEmpty(String.valueOf(layout), "layout不能为空");
        QueryWrapper<VideoScreen> queryWrapper = new QueryWrapper();
        queryWrapper.lambda().eq(VideoScreen::getProjectId, projectId);
        queryWrapper.lambda().eq(VideoScreen::getType, type);
        queryWrapper.lambda().eq(VideoScreen::getName, name);
        queryWrapper.lambda().eq(VideoScreen::getLayout, layout);
        VideoScreen videoScreen = getBaseMapper().selectOne(queryWrapper);
        return  JsonResult.Success().setData(videoScreen);
    }

    /***
     * 保存预设布局、对应窗口、摄像头信息
     * @param requestParam
     * @return
     */
    public JsonResult editCameraPlan(VideoScreen requestParam) {
        try {
           saveOrUpdate(requestParam);
        }catch (Exception e){
            return JsonResult.getFailResult("编辑布局失败"+e.getMessage());
        }
        return JsonResult.Success("编辑布局成功");
    }
}
