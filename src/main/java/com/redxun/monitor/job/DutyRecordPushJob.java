package com.redxun.monitor.job;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.core.kafka.KafkaXinkeCloudProducer;
import com.redxun.core.kafka.KafkaXinkeProducer;
import com.redxun.monitor.core.service.ShiftTypeConfigServiceImpl;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * <p>
 * 交接班记录推送任务
 * </p>
 *
 * @author chenxin
 * @since 2023/3/15
 */
@Slf4j
@Component
public class DutyRecordPushJob extends IJobHandler {

    @Autowired
    private ShiftTypeConfigServiceImpl handoverShiftService;

    @Resource
    private KafkaXinkeProducer kafkaXinkeProducer;

    @Resource
    private KafkaXinkeCloudProducer kafkaXinkeCloudProducer;


    @Override
    @XxlJob("dutyRecordPushJob")
    public void execute() {
        log.info("开始发送DMP交接班数据");
        JSONArray jsonArray = handoverShiftService.queryDutyRecordList();
        jsonArray.forEach(json -> {
            log.info("推送DMP交接班数据为{}", JSONObject.toJSON(json));
            //kafkaXinkeProducer.send("huiyun3_anjian_RandCdata", json);
            kafkaXinkeCloudProducer.send("huiyun3_anjian_RandCdata", json);
        });
    }

}