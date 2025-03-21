package com.redxun.monitor.job;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.redxun.core.kafka.KafkaXinkeCloudProducer;
import com.redxun.core.kafka.KafkaXinkeProducer;
import com.redxun.monitor.core.dto.xinke.SysLogSendMessage;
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
public class SysLogJob extends IJobHandler {

    @Resource
    private KafkaXinkeProducer kafkaXinkeProducer;

    @Resource
    private KafkaXinkeCloudProducer kafkaXinkeCloudProducer;

    @Autowired
    SystemOperationLogServiceImpl systemOperationLogService;

    @Override
    @XxlJob("sysLogJob")
    public void execute() {
        try {
            log.info("-------------------开始发送DMP系统运行日志数据-----------------");
            List<SysLogSendMessage> systemLogList = systemOperationLogService.querySystemLogList();
            log.info("查询出的DMP系统运行日志条数为【{}】", systemLogList.size());
            if (CollectionUtil.isNotEmpty(systemLogList)) {
                systemLogList.forEach(systemLogSendMessage -> {
                    log.info("推送DMP系统运行日志数据体：{}", JSONObject.toJSONString(systemLogSendMessage));
                    //kafkaXinkeProducer.send("huiyun3_anjian_RandCdata", systemLogSendMessage);
                    kafkaXinkeCloudProducer.send("huiyun3_anjian_RandCdata", systemLogSendMessage);
                });
            }
        } catch (Exception e) {
            log.error("发送DMP系统运行日志数据异常：", e);
        }
    }
}
