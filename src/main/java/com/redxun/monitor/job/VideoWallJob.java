package com.redxun.monitor.job;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.redxun.monitor.config.KafkaHuidaProducer;
import com.redxun.monitor.core.dto.PatrolDTO;
import com.redxun.monitor.core.dto.VideoScreenDTO;
import com.redxun.monitor.util.DateConvertUtil;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;
import java.io.IOException;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.quartz.SimpleScheduleBuilder.simpleSchedule;

/**
 * @Description 视频墙轮询
 * @author LuoGuangyi
 * @version 1.0.0
 * @createTime  2021/06/10 14:38
 * @Since
 */
@DisallowConcurrentExecution
@PersistJobDataAfterExecution
@Slf4j
public class VideoWallJob extends QuartzJobBean {
    /**
     * 视频轮询计划ID
     */
    private String dictId;

    /**
     * 项目id
     */
    private String projectId;


    @Autowired
    KafkaHuidaProducer kafkaProducer;

    private static Map<String,Integer> indexMap = new HashMap<>();
    @Override
    protected void executeInternal(JobExecutionContext context) {
        try {
            JobDataMap mergedJobDataMap = context.getMergedJobDataMap();
            Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(mergedJobDataMap.get("monitor")), Map.class);
            List<PatrolDTO>  patrols = JSONObject.parseArray(JSONObject.toJSONString(map.get("patrols")), PatrolDTO.class);
            String windowNum = String.valueOf(map.get("windowNum"));
            Integer index = getNextPatrol(windowNum, patrols);
            log.info("巡视计划[{}]窗口[{}]开始{},设置时间[{}]",dictId, DateUtil.format(context.getScheduledFireTime(), DatePattern.NORM_DATETIME_MS_PATTERN));
            Date startTime = DateConvertUtil.localDateTime2Date(DateConvertUtil.plus(DateConvertUtil.date2LocalDateTime(context.getScheduledFireTime()), 15, ChronoUnit.SECONDS));
            mergedJobDataMap.put("index",index-1);
//            reFireJob(context, mergedJobDataMap,startTime);
            log.info("巡视计划[{}]窗口[{}]:{}----------------结束---------------------",dictId,windowNum);
            //在轮询视频
            VideoScreenDTO videoScreen = new VideoScreenDTO();
            videoScreen.setCode(2);
            videoScreen.setWindowNum(windowNum);
            videoScreen.setObjectId(patrols.get(index).getId());
            log.info("执行轮询计划获取项目ID：{}",mergedJobDataMap.getString("projectId"));
            videoScreen.setProjectId(mergedJobDataMap.getString("projectId"));
//            videoWallDTO.setProjectId("Pj1101050001");
            JSONObject jsonObject = (JSONObject) JSONObject.toJSON(videoScreen);
            kafkaProducer.send(jsonObject);
        } catch (Exception e) {
            log.error("job hander error", e);
        }

    }

    private Integer getNextPatrol(String windowNum, List<PatrolDTO>  patrols){
        Integer index = indexMap.get(windowNum);
        if (index != null){
            index+=1;
            if(index>= patrols.size()){
                index = 0;
            }
        }else {
            index =0 ;
        }
        indexMap.put(windowNum,index);
        return index;
    }

    private void reFireJob(JobExecutionContext context, JobDataMap mergedJobDataMap, Date startTime) throws SchedulerException, IOException {
        Scheduler scheduler = context.getScheduler();
        Trigger trigger = context.getTrigger();
        Trigger newTrigger = TriggerBuilder.newTrigger()
                .startAt(startTime)
                .withIdentity(trigger.getKey())
                .usingJobData(mergedJobDataMap)
                .withSchedule(simpleSchedule().withMisfireHandlingInstructionIgnoreMisfires()).build();
        Date rescheduleJob = scheduler.rescheduleJob(trigger.getKey(), newTrigger);
    }


    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }


    public String getDictId() {
        return dictId;
    }

    public void setDictId(String dictId) {
        this.dictId = dictId;
    }
}
