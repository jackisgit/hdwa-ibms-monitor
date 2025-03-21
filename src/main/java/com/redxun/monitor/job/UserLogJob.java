package com.redxun.monitor.job;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.redxun.core.kafka.KafkaXinkeCloudProducer;
import com.redxun.core.kafka.KafkaXinkeProducer;
import com.redxun.monitor.core.dto.xinke.UserLogSendMessage;
import com.redxun.monitor.core.service.SystemOperationLogServiceImpl;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author szj
 * @createTime 2023/12/12
 * @description
 */
@Slf4j
@Component
public class UserLogJob extends IJobHandler {

    @Resource
    private KafkaXinkeProducer kafkaXinkeProducer;

    @Resource
    private KafkaXinkeCloudProducer kafkaXinkeCloudProducer;

    @Autowired
    SystemOperationLogServiceImpl systemOperationLogService;

    @Override
    @XxlJob("userLogJob")
    public void execute() {
        try {
            log.info("-------------------开始发送DMP用户日志数据-----------------");
            List<UserLogSendMessage> userLogList = systemOperationLogService.queryUserLogList();
            log.info("查询出的DMP用户日志条数为【{}】", userLogList.size());
            if (CollectionUtil.isNotEmpty(userLogList)) {
                userLogList.forEach(userLogSendMessage -> {
                    log.info("推送DMP用户日志数据体：{}", JSONObject.toJSONString(userLogSendMessage));
                    //kafkaXinkeProducer.send("huiyun3_anjian_RandCdata", userLogSendMessage);
                    kafkaXinkeCloudProducer.send("huiyun3_anjian_RandCdata", userLogSendMessage);
                });
            }
        } catch (Exception e) {
            log.error("发送DMP用户日志数据异常：", e);
        }
    }
}
