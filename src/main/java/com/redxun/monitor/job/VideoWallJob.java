package com.redxun.monitor.job;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.redxun.core.kafka.KafkaHuidaProducer;
import com.redxun.monitor.core.dto.PatrolDTO;
import com.redxun.monitor.core.dto.VideoScreenDTO;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.quartz.QuartzJobBean;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 视频墙轮询
 * @author Liurs
 * @version 1.0.0
 * @createTime  2023/08/28 14:38
 */
@DisallowConcurrentExecution
@PersistJobDataAfterExecution
@Slf4j
public class VideoWallJob extends QuartzJobBean {

    @Autowired
    KafkaHuidaProducer kafkaProducer;

    /**
     * 视频墙发送topic
     */
    @Value("${spring.kafka.huida.producer.topics}")
    private String topicCloudMonitor;

    private static Map<String,Integer> indexMap = new HashMap<>();
    @Override
    protected void executeInternal(JobExecutionContext context) {
        try {
            JobDataMap mergedJobDataMap = context.getMergedJobDataMap();
            Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(mergedJobDataMap.get("monitor")), Map.class);
            List<PatrolDTO>  patrols = JSONObject.parseArray(JSONObject.toJSONString(map.get("patrols")), PatrolDTO.class);
            String id = String.valueOf(map.get("id"));
            String windowNum = String.valueOf(map.get("windowNum"));
            Integer index = getNextPatrol(windowNum, patrols);
            //log.info("巡视计划[{}]窗口[{}]开始{},设置时间[{}]",id, DateUtil.format(context.getScheduledFireTime(), DatePattern.NORM_DATETIME_MS_PATTERN));
            mergedJobDataMap.put("index",index-1);
            //log.info("巡视计划[{}]窗口[{}]:{}----------------结束---------------------",id,windowNum);
            VideoScreenDTO videoScreen = new VideoScreenDTO();
            videoScreen.setCode(2);
            videoScreen.setWindowNum(windowNum);
            videoScreen.setObjectId(patrols.get(index).getId());
            //log.info("执行轮询计划获取项目ID：{}",mergedJobDataMap.getString("projectId"));
            videoScreen.setProjectId(mergedJobDataMap.getString("projectId"));
            JSONObject jsonObject = (JSONObject) JSONObject.toJSON(videoScreen);
            //log.info("巡视计划数据体：{}", JSONObject.toJSONString(jsonObject));
            kafkaProducer.send(topicCloudMonitor, jsonObject);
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

}
