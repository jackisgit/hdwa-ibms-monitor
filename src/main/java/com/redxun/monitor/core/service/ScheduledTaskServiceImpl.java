package com.redxun.monitor.core.service;

import com.redxun.monitor.influx.service.InfluxDBReportFormCommonServiceImpl;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author Liurs
 * @version 1.0
 * @description: 定时任务
 * @date 2023/10/26 9:11
 */
@Slf4j
@Component
public class ScheduledTaskServiceImpl extends IJobHandler {


    @Autowired
    private ReportFormCommonServiceImpl reportFormCommonService;

    @Autowired
    private InfluxDBReportFormCommonServiceImpl influxDBReportFormCommonService;


    @Value("${useInfluxDB}")
    private boolean useInfluxDB;

    @XxlJob("queryDmpData")
    @Override
    public void execute() {
        log.info("定时任务执行：查询DMP点位");
        //区分iotdb和fluxdb
        if (useInfluxDB) {
            influxDBReportFormCommonService.queryDmp();
        } else {
            reportFormCommonService.queryDmp();
        }
    }
}
