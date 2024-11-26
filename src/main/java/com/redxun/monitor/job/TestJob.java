package com.redxun.monitor.job;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2024/11/26
 */
@RestController
@RequestMapping("/monitor/testJob")
public class TestJob {

    @Autowired
    private DutyRecordPushJob dutyRecordPushJob;

    @Autowired
    private SysLogJob sysLogJob;

    @Autowired
    private UserLogJob userLogJob;

    @GetMapping("/dutyRecordPushJob")
    public void dutyRecordPushJob() {
        dutyRecordPushJob.execute();
    }


    @GetMapping("/sysLogJob")
    public void sysLogJob() {
        sysLogJob.execute();
    }


    @GetMapping("/userLogJob")
    public void userLogJob() {
        userLogJob.execute();
    }
}
