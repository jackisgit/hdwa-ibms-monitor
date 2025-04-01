package com.redxun.monitor.job;

import com.redxun.monitor.core.service.StatisticsServiceImpl;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Component
public class StatisticsJob extends IJobHandler {

    @Autowired
    private StatisticsServiceImpl statisticsService;

    private final ExecutorService executorService = Executors.newFixedThreadPool(4);

    @Override
    @XxlJob("reloadData")
    public void execute() {
        log.warn("-------------------开始刷新数据-----------------");

        // 项目信息
        executorService.submit(() -> {
            statisticsService.basicInfo(1);
        });

        // 客流统计
        executorService.submit(() -> {
            statisticsService.passengerFlow(1);
        });

        // 环境品质
        executorService.submit(() -> {
            statisticsService.environmentalQualityData(1);
            statisticsService.environmentalQualityProject();
        });

        // 加载使用率数据
        executorService.submit(() -> {
            statisticsService.systemStatusProject();
            statisticsService.equipmentFault();
            statisticsService.queryEnergyQuotaData();
        });

        log.warn("-------------------刷新数据结束-----------------");
    }
}