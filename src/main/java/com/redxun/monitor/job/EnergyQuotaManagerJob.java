package com.redxun.monitor.job;

import com.redxun.monitor.core.service.EnergyQuotaDataServiceImpl;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <p>
 * 能源定额数据处理
 * </p>
 *
 * @author abao
 * @since 2024/9/3
 */
@Slf4j
@Component
public class EnergyQuotaManagerJob extends IJobHandler {

    @Autowired
    private EnergyQuotaDataServiceImpl energyQuotaDataService;


    @Override
    @XxlJob("clearEnergyQuotaJob")
    public void execute() {
        log.info("开始清理能源定额缓存数据");
        energyQuotaDataService.clearEnergyQuota();
    }

}