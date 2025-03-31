package com.redxun.monitor.job;

import com.redxun.monitor.core.service.StatisticsServiceImpl;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public class StatisticsJob extends IJobHandler {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private StatisticsServiceImpl statisticsService;

    private static final String PROJECT_INFO_KEY = "jd-largeScreen-projectInfo";

    private static final String PASSENGER_FLOW_KEY = "jd-largeScreen-passengerFlow";

    private static final String ENVIRONMENTAL_QUALITY_KEY = "jd-largeScreen-environmentalQualityData";

    @Override
    @XxlJob("reloadData")
    public void execute() {
        log.warn("-------------------开始刷新数据-----------------");
        //项目信息
        redisTemplate.delete(PROJECT_INFO_KEY);
        statisticsService.basicInfo();

        //客流统计
        //redisTemplate.delete(PASSENGER_FLOW_KEY);
        //statisticsService.passengerFlow();

        //环境品质
        redisTemplate.delete(ENVIRONMENTAL_QUALITY_KEY);
        statisticsService.environmentalQualityData();

        //加载使用率数据
        statisticsService.systemStatusProject();
        statisticsService.equipmentFault();
        statisticsService.environmentalQualityProject();
        statisticsService.queryEnergyQuotaData();
        log.warn("-------------------刷新数据结束-----------------");
    }
}