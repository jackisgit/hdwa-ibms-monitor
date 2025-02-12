package com.redxun.monitor.influx.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @author abao
 * @since 2024/11/22
 * 加载数据多线程配置
 */
@Configuration
public class InfluxDBMoveConfig {

    @Bean(name = "influxDBMoveProjectExecutor")
    public ThreadPoolExecutor influxDBMoveProjectExecutor() {
        return new ThreadPoolExecutor(10, 20, 2L,
                TimeUnit.SECONDS, new ArrayBlockingQueue<>(80000), new ThreadPoolExecutor.CallerRunsPolicy());
    }

    @Bean(name = "influxDBMoveExecutor")
    public ThreadPoolExecutor influxDBMoveExecutor() {
        return new ThreadPoolExecutor(60, 120, 2L,
                TimeUnit.SECONDS, new ArrayBlockingQueue<>(80000), new ThreadPoolExecutor.CallerRunsPolicy());
    }


    @Bean(name = "influxDBQueryExecutor")
    public ThreadPoolExecutor influxDBQueryExecutor() {
        return new ThreadPoolExecutor(40, 80, 2L,
                TimeUnit.SECONDS, new ArrayBlockingQueue<>(80000), new ThreadPoolExecutor.CallerRunsPolicy());
    }
}
