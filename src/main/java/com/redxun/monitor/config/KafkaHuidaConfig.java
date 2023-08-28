package com.redxun.monitor.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ContainerProperties;

import java.util.Map;

/**
 * @author Liurs
 * @description: kafka配置
 * @date 2023/08/24 10:52
 */
@Slf4j
@Configuration
@EnableConfigurationProperties({KafkaHuidaProperties.class})
@ConditionalOnProperty(prefix = "spring.kafka.huida",name = "enable",havingValue = "true")
public class KafkaHuidaConfig implements InitializingBean {


    private final KafkaHuidaProperties properties;

    public KafkaHuidaConfig(KafkaHuidaProperties properties) {
        this.properties = properties;
    }

    /***
     *  构造消费者属性map，ConsumerConfig中的可配置属性比spring boot自动配置要多
     */
    private Map<String, Object> consumerProperties(){
        return properties.buildConsumerProperties();
    }

    /**
     * 不使用spring boot默认方式创建的DefaultKafkaConsumerFactory，重新定义创建方式
     */
    @Bean("consumerFactory")
    public DefaultKafkaConsumerFactory consumerFactory(){
        return new DefaultKafkaConsumerFactory(consumerProperties());
    }

    /***
     * 个性化定义消费者
     */
    @Bean("listenerContainerFactory")
    public ConcurrentKafkaListenerContainerFactory listenerContainerFactory(DefaultKafkaConsumerFactory consumerFactory) {
        //指定使用DefaultKafkaConsumerFactory
        ConcurrentKafkaListenerContainerFactory factory = new ConcurrentKafkaListenerContainerFactory();
        factory.setConsumerFactory(consumerFactory);

//        //设置消费者ack模式为手动，看需求设置
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
        //设置可批量拉取消息消费，拉取数量一次3，看需求设置
        factory.setConcurrency(1);
        factory.setBatchListener(true);
        return factory;
    }

    /***
     * 创建生产者配置map，ProducerConfig中的可配置属性比spring boot自动配置要多
     */
    private Map<String, Object> producerProperties(){

        return properties.buildProducerProperties();
    }

    /**
     * 不使用spring boot的KafkaAutoConfiguration默认方式创建的DefaultKafkaProducerFactory，重新定义
     * @return
     */
    @Bean("huidaProduceFactory")
    public DefaultKafkaProducerFactory produceFactory(){
        return new DefaultKafkaProducerFactory(producerProperties());
    }


    /**
     * 不使用spring boot的KafkaAutoConfiguration默认方式创建的KafkaTemplate，重新定义
     * @param huidaProduceFactory
     * @return
     */
    @Bean(name = "kafkaHuidaTemplate")
    public KafkaTemplate kafkaTemplate(DefaultKafkaProducerFactory huidaProduceFactory){
        return new KafkaTemplate(huidaProduceFactory);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
    }

}
