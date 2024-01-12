package com.redxun.monitor.core.service;

import com.redxun.monitor.core.entity.SystemOperationLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author liurs
 * @Date 2024-01-11
 */
@Slf4j
@Component
@Order(-10)
public class InitOperatorLogIndex implements CommandLineRunner {

    @Resource
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Override
    public void run(String... args) throws Exception {
        log.info("开始创建索引：ibms_operator_log");
        if(!this.elasticsearchRestTemplate.indexExists(SystemOperationLog.class)){
        	this.elasticsearchRestTemplate.createIndex(SystemOperationLog.class);
        }
        this.elasticsearchRestTemplate.putMapping(SystemOperationLog.class);
        log.info("索引创建成功，开始测试创建日志数据");
    }
}
