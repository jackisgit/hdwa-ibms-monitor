package com.redxun.monitor.core.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.redxun.monitor.util.DateConvertUtil;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.quartz.impl.matchers.GroupMatcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import static org.quartz.SimpleScheduleBuilder.simpleSchedule;

/**
 * @description:报警定时任务服务
 * @author:LuoGuanhyi
 * @company:PersagyTechnologyCo.,Ltd
 * @since:2020/9/18 001820:11
 * @version:V1.0
 **/
@Slf4j
@Service
public class QuartzServiceImpl {

    @Autowired
    @Qualifier("quartzScheduler")
    Scheduler quartzScheduler;

    /**
     * @param startTime    : 任务应该触发时间
     * @param beforeMinute : 提前分钟数
     * @param jobName      : job名称
     * @param jobGroupName : job分组
     * @param jobDataMap   :触发器的数据（任务相关的数据都放在这里）
     * @param jobClass     : 任务类
     * @return
     * @throws SchedulerException
     * @description: 添加单次的定时任务（自动覆盖）
     * @author: LuoGuangyi
     * @createTime: 2021/03/29 14:59
     */
    public void addSingleJob(String mode, Date startTime, long beforeMinute, String jobName, String jobGroupName, JobDataMap jobDataMap, Class<? extends Job> jobClass)  {
        try {
            JobKey jobKey = new JobKey(jobName, jobGroupName);
            JobDetail jobDetail = JobBuilder.newJob(jobClass).withIdentity(jobKey).requestRecovery().build();

            //1.重新组装参数 获取播放方式
            JobDataMap dataMap = new JobDataMap();
            dataMap.put("dictId", jobDataMap.get("dictId"));
            dataMap.put("groupCode", jobDataMap.getString("groupCode"));
            dataMap.put("projectId", jobDataMap.getString("projectId"));
            dataMap.put("monitor", jobDataMap.get("monitor"));
            JSONArray jsonArray = new JSONArray();
            jsonArray.add(JSONObject.parseObject(JSONObject.toJSONString(jobDataMap.get("monitor"), SerializerFeature.WriteMapNullValue)));

            // 1、立即开始单次播放 (1,0) 2、定时开始单次播放(0,0) 3、立即开始循环播放(1,1) 4、定时开始循环播放(0,1)
            //model 播放方式： 单次0  循环1
            // 执行方式：定时轮询0 1开始轮询1
            String model = jobDataMap.getString("model");
            int triggerRepeatCount = 0;
            int  withRepeatCount =0;

            if ("1".equals(mode) && "1".equals(model)) {
                triggerRepeatCount = SimpleTrigger.REPEAT_INDEFINITELY;
                withRepeatCount = SimpleTrigger.MISFIRE_INSTRUCTION_RESCHEDULE_NEXT_WITH_EXISTING_COUNT;
            }
            if ("0".equals(mode) && "1".equals(model)) {
                triggerRepeatCount = SimpleTrigger.REPEAT_INDEFINITELY;
                withRepeatCount = SimpleTrigger.MISFIRE_INSTRUCTION_RESCHEDULE_NEXT_WITH_EXISTING_COUNT;
            }
            Integer period = Integer.valueOf(String.valueOf(jobDataMap.get("period")));
            if (Integer.valueOf(String.valueOf(jobDataMap.get("period")))!=null){
                withRepeatCount = period;
            }
            if (mode.equals("1")) {
                if (model.equals("1")){
                    //立即开始
                    //不加同步控制，并发添加修改很大几率报错！！！！
                    synchronized (jobKey.toString().intern()) {
                        Trigger trigger = TriggerBuilder.newTrigger()
                                //默认触发器名称，和jobName一一对应，一个任务有多个触发器的时候需要修改
                                .withIdentity("trigger_" + jobName, jobGroupName)
                                .usingJobData(dataMap)
                                //错过策略：由于停机等情况错过的任务继续补执行，一条不漏
                                .withSchedule(simpleSchedule().
                                        withIntervalInSeconds(withRepeatCount).
                                        withRepeatCount(triggerRepeatCount).
                                        withMisfireHandlingInstructionIgnoreMisfires()).build();
                        //已经存在的job实例和触发器自动覆盖 job实 例 唯 一标识：
                        HashSet<Trigger> triggerSet = new HashSet<Trigger>();
                        log.warn("{}当前时间立即执行,执行间隔{}秒", jobKey ,withRepeatCount);
                        triggerSet.add(trigger);
                        quartzScheduler.scheduleJob(jobDetail, triggerSet, true);
                }
                }else if (model.equals("0")){
                    //立即开始 单次执行
                    synchronized (jobKey.toString().intern()) {
                        Trigger trigger = TriggerBuilder.newTrigger()
                                //默认触发器名称，和jobName一一对应，一个任务有多个触发器的时候需要修改
                                .withIdentity("trigger_" + jobName, jobGroupName)
                                .startNow()
                                .usingJobData(dataMap)
                                //错过策略：由于停机等情况错过的任务继续补执行，一条不漏
                                .withSchedule(simpleSchedule().
                                        withIntervalInSeconds(withRepeatCount).
                                        withRepeatCount(Integer.valueOf(String.valueOf(jobDataMap.get("size")))).
                                        withMisfireHandlingInstructionIgnoreMisfires()).build();
                        //已经存在的job实例和触发器自动覆盖 job实 例 唯 一标识：
                        HashSet<Trigger> triggerSet = new HashSet<Trigger>();
                        log.warn("{}当前时间立即执行,只执行{}次,执行间隔{}秒", jobKey, Integer.valueOf(String.valueOf(jobDataMap.get("size"))),withRepeatCount);
                        triggerSet.add(trigger);
                        quartzScheduler.scheduleJob(jobDetail, triggerSet, true);
                    }
                }
            } else {
                if (startTime.before(new Date())) {
                    log.error("执行时间【{}】为历史时间，没有机会执行；{}", DateConvertUtil.formatDate(startTime), jobKey);
                    return;
                }
                //处理提前执行时间
                Date warnTime = beforeMinute == 0 ? startTime : DateConvertUtil.localDateTime2Date(DateConvertUtil.date2LocalDateTime(startTime).minusMinutes(beforeMinute));
                //不加同步控制，并发添加修改很大几率报错！！！！
                if (model.equals("1")){
                    synchronized (jobKey.toString().intern()) {
                        Trigger trigger = TriggerBuilder.newTrigger().startAt(warnTime)
                                //默认触发器名称，和jobName一一对应，一个任务有多个触发器的时候需要修改
                                .withIdentity("trigger_" + jobName, jobGroupName)
                                .usingJobData(dataMap)
                                //错过策略：由于停机等情况错过的任务继续补执行，一条不漏
                                .withSchedule(simpleSchedule().
                                        withIntervalInSeconds(withRepeatCount).
                                        withRepeatCount(triggerRepeatCount).
                                        withMisfireHandlingInstructionIgnoreMisfires()).build();
                        //已经存在的job实例和触发器自动覆盖 job实 例 唯 一标识：
                        HashSet<Trigger> triggerSet = new HashSet<Trigger>();
                        Date fireTime = trigger.getFireTimeAfter(DateUtil.offsetMinute(warnTime, -1).toJdkDate());
                        if (fireTime != null) {
                            log.info("{}执行时间为:【{}】，设置时间为【{}】,提前分钟数：{}", jobKey, DateConvertUtil.formatDate(fireTime), DateConvertUtil.formatDate(warnTime), beforeMinute);
                        } else {
                            log.warn("执行时间为 空!,添加的任务没有机会执行{}", jobKey);
                        }
                        triggerSet.add(trigger);
                        quartzScheduler.scheduleJob(jobDetail, triggerSet, true);
                    }
                }else if (model.equals("0")){
                    synchronized (jobKey.toString().intern()) {
                        Trigger trigger = TriggerBuilder.newTrigger().startAt(warnTime)
                                //默认触发器名称，和jobName一一对应，一个任务有多个触发器的时候需要修改
                                .withIdentity("trigger_" + jobName, jobGroupName)
                                .usingJobData(dataMap)
                                //错过策略：由于停机等情况错过的任务继续补执行，一条不漏
                                .withSchedule(simpleSchedule().
                                        withIntervalInSeconds(withRepeatCount).
                                        withRepeatCount(Integer.valueOf(String.valueOf(jobDataMap.get("size")))).
                                        withMisfireHandlingInstructionIgnoreMisfires()).build();
                        //已经存在的job实例和触发器自动覆盖 job实 例 唯 一标识：
                        HashSet<Trigger> triggerSet = new HashSet<Trigger>();
                        Date fireTime = trigger.getFireTimeAfter(DateUtil.offsetMinute(warnTime, -1).toJdkDate());
                        if (fireTime != null) {
                            log.info("{}执行时间为:【{}】，设置时间为【{}】,提前分钟数：{}", jobKey, DateConvertUtil.formatDate(fireTime), DateConvertUtil.formatDate(warnTime), beforeMinute);
                        } else {
                            log.warn("执行时间为 空!,添加的任务没有机会执行{}", jobKey);
                        }
                        triggerSet.add(trigger);
                        quartzScheduler.scheduleJob(jobDetail, triggerSet, true);
                    }
                }

            }
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    /**
     * @param startTime:
     * @param endTime:
     * @param beforeMinute:
     * @param jobName:
     * @param jobGroupName:
     * @param jobDataMap:
     * @param jobClass:
     * @param timeInterval: 例子：DateBuilder.IntervalUnit.DAY
     * @param unit:
     * @description: 循环的定时任务
     * @author: LuoGuangyi
     * @createTime: 2021/03/30 16:56
     * @return: void
     * @expression
     */
    public void addCycleJob(Date startTime, Date endTime, long beforeMinute, String jobName, String jobGroupName, JobDataMap jobDataMap, Class<? extends Job> jobClass, int timeInterval, DateBuilder.IntervalUnit unit) throws SchedulerException {
        JobKey jobKey = new JobKey(jobName, jobGroupName);
        if (startTime.before(new Date())) {
            log.error("执行时间【{}】为历史时间，没有机会执行；{}", DateConvertUtil.formatDate(startTime), jobKey);
            return;
        }
        //处理提前执行时间
        Date warnTime = beforeMinute == 0 ? startTime : DateConvertUtil.localDateTime2Date(DateConvertUtil.date2LocalDateTime(startTime).minusMinutes(beforeMinute));
        //不加同步控制，并发添加修改很大几率报错！！！！
        synchronized (jobKey.toString().intern()) {
            JobDetail jobDetail = JobBuilder.newJob(jobClass).withIdentity(jobKey).requestRecovery().build();
            CalendarIntervalTrigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("trigger_" + jobName, jobGroupName)
                    .withSchedule(CalendarIntervalScheduleBuilder.calendarIntervalSchedule()
                            .withInterval(timeInterval, unit).withMisfireHandlingInstructionIgnoreMisfires())
                    .startAt(warnTime)
                    .endAt(endTime)
                    .usingJobData(jobDataMap).build();
            //已经存在的job实例和触发器自动覆盖 job实 例 唯 一标识：
            HashSet<Trigger> triggerSet = new HashSet<Trigger>();
            Date fireTime = trigger.getFireTimeAfter(DateUtil.offsetMinute(warnTime, -1).toJdkDate());
            if (fireTime != null) {
                log.info("{}执行时间为:【{}】，设置时间为【{}】,提前分钟数：{}", jobKey, DateConvertUtil.formatDate(fireTime), DateConvertUtil.formatDate(warnTime), beforeMinute);
            } else {
                log.warn("执行时间为 空!,添加的任务没有机会执行{}", jobKey);
            }
            triggerSet.add(trigger);
            quartzScheduler.scheduleJob(jobDetail, triggerSet, true);
        }
    }

    /**
     * @param startTime:
     * @param beforeMinute:
     * @param jobName:
     * @param jobGroupName:
     * @param jobDataMap:
     * @param jobClass:
     * @description: 添加单次的定时任务（自动覆盖）
     * @author: LuoGuangyi
     * @createTime: 2021/03/30 10:41
     * @return: void
     * @expression
     */
    public void addSingleJob(String startTime, long beforeMinute, String jobName, String jobGroupName, JobDataMap jobDataMap, Class<? extends Job> jobClass) throws SchedulerException {
        addSingleJob(null, DateConvertUtil.parseDate(startTime), beforeMinute, jobName, jobGroupName, jobDataMap, jobClass);
    }

    /**
     * @param jobName:job名称
     * @param jobGroupName:job分组名称
     * @description:删除定时任务
     * @exception:
     * @author: LuoGuangyi
     * @company: Persagy Technology Co.,Ltd
     * @return: java.lang.String
     * @since: 2020/09/29 9:23
     * @version: V1.0
     */
    public String deleteJob(String jobName, String jobGroupName) throws SchedulerException {
        JobKey jobKey = new JobKey(jobName, jobGroupName);
        synchronized (jobKey.toString().intern()) {
            boolean checkExists = quartzScheduler.checkExists(jobKey);
            if (checkExists) {
                quartzScheduler.deleteJob(jobKey);
                log.warn("删除定时任务{}", jobKey);
            } else {
                log.warn("定时任务不存在{}", jobKey);
            }

        }
        return "success!";
    }


    public synchronized String deleteJobByJobGroupNames(String jobGroupName) throws SchedulerException {
        GroupMatcher<JobKey> matcher = GroupMatcher.groupEquals(jobGroupName);
        Set<JobKey> jobkeySet = quartzScheduler.getJobKeys(matcher);
        log.info("要删除的任务为：[{}]", JSONObject.toJSONString(jobkeySet));
        if (CollectionUtil.isNotEmpty(jobkeySet)) {
            quartzScheduler.deleteJobs(jobkeySet.stream().collect(Collectors.toList()));
        }
        return "success!";
    }


}
