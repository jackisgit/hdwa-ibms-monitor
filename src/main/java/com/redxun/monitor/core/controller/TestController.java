package com.redxun.monitor.core.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.redxun.core.kafka.KafkaXinkeProducer;
import com.redxun.monitor.core.dto.xinke.WorkCalendarSendMessage;
import com.redxun.monitor.core.service.SystemOperationLogServiceImpl;
import com.redxun.monitor.core.service.WorkCalendarPushServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author szj
 * @createTime 2023/12/12
 * @description
 */
@RestController
@Slf4j
public class TestController {

    @Resource
    private KafkaXinkeProducer kafkaXinkeProducer;

    @Autowired
    SystemOperationLogServiceImpl systemOperationLogService;

    @Autowired
    WorkCalendarPushServiceImpl workCalendarPushService;

    @PostMapping("testSend")
    public void testSend() {
        try {
            log.info("-------------------开始发送信科开闭店时间数据-----------------");
            List<WorkCalendarSendMessage> workCalendarDataList = workCalendarPushService.queryWorkCalendarList();
            log.info("查询出的信科开闭店时间数据条数为【{}】", workCalendarDataList.size());
            if (CollectionUtil.isNotEmpty(workCalendarDataList)) {
                workCalendarDataList.forEach(workCalendarSendMessage -> {
                    log.info("信科开闭店时间数据体：{}", JSONObject.toJSONString(workCalendarSendMessage));
                    kafkaXinkeProducer.send("huiyun3_anjian_RandCdata", workCalendarSendMessage);
                });
            }
        } catch (Exception e) {
            log.error("发送开闭店时间数据异常：", e);
        }
    }
}
