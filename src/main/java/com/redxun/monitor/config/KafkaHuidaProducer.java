package com.redxun.monitor.config;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

/**
 * @description: kafka生产者
 * @author LiuRS
 * @date 2023/8/24 10:53
 */
@Configuration
@Slf4j
@ConditionalOnProperty(prefix = "spring.kafka.huida",name = "enable",havingValue = "true")
public class KafkaHuidaProducer {

    @Autowired
    private KafkaTemplate<String, Object> kafkaHuidaTemplate;

    /**
     * 云端报警发送topic
     */
    @Value("${spring.kafka.huida.producer.topics}")
    private String topicCloudMonitor;


    public void send(JSONObject message) {
        ListenableFuture<SendResult<String, Object>> future = kafkaHuidaTemplate.send(topicCloudMonitor, JSONObject.toJSONString(message));
        future.addCallback(new ListenableFutureCallback<SendResult<String, Object>>() {
            @Override
            public void onFailure(Throwable throwable) {
                log.info(topicCloudMonitor + " - kafka发送消息失败：" + throwable.getMessage());
            }

            @Override
            public void onSuccess(SendResult<String, Object> stringObjectSendResult) {
                log.info(topicCloudMonitor + " - kafka发送消息成功：" + stringObjectSendResult.toString());
            }
        });


    }
}