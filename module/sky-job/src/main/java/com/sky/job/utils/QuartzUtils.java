package com.sky.job.utils;

import com.sky.job.domain.Job;
import org.quartz.*;

public class QuartzUtils {

    /**
     * 创建定时任务
     */
    public static void createQuartzJob(Scheduler scheduler, Job job) throws SchedulerException {
        // 1. 创建 SchedulerFactory
        // 2. 定义 JobDetail（绑定 Job 类）
        Long jobId = job.getJobId();
        Class<? extends org.quartz.Job> jobClass = getQuartzJobClass(job);
        JobDetail jobDetail = JobBuilder.newJob(jobClass).withIdentity(getQuartzJobKey(jobId)).build();
        //
        jobDetail.getJobDataMap().put("jobData", job);

        // 3. 定义 Trigger（触发器，设定执行时间） 和 schedBuilder
        CronScheduleBuilder cronScheduleBuilder = getCronScheduleBuilder(job);
        Trigger trigger = TriggerBuilder.newTrigger().withIdentity(getTriggerKey(jobId)).withSchedule(cronScheduleBuilder).build();
        // 4. 将 Job 和 Trigger 注册到 Scheduler

        //判断是否存在相同任务 存在先删除
        if (scheduler.checkExists(getQuartzJobKey(jobId))){
            scheduler.deleteJob(getQuartzJobKey(jobId));
        }
        //判断是任务是否过期 没有可执行的机会 比如仅执行一次的任务"0 0 10 1 1 ? 2020"  2020年1月1日上午10点 但已过2020年1月1日不会再有执行机会

        if (CronUtils.getNextExecution(job.getCronExpression())!=null){
            // 5. 启动 Scheduler
            scheduler.scheduleJob(jobDetail, trigger);
        }
        //如果任务是停用状态
        if ("1".equals(job.getJobStatus())){
            scheduler.pauseJob(getQuartzJobKey(jobId));
        }
    }

    public static Class<? extends org.quartz.Job> getQuartzJobClass(Job job) {
        String concurrent = job.getConcurrent();
        return "0".equals(concurrent) ? DefaultQuartzJob.class : DisallowConcurrentQuartzJob.class;
    }

    public static JobKey getQuartzJobKey(Long jobId) {
        return JobKey.jobKey("Job:" + jobId);
    }

    public static TriggerKey getTriggerKey(Long jobId) {
        return TriggerKey.triggerKey("Job:" + jobId);
    }

    public static CronScheduleBuilder getCronScheduleBuilder(Job job) {
        CronScheduleBuilder cronScheduleBuilder = CronScheduleBuilder.cronSchedule(job.getCronExpression());
        String misfirePolicy = job.getMisfirePolicy();
        return switch (misfirePolicy) {
            case "1" -> {
                //立即补所有遗漏触发
                cronScheduleBuilder.withMisfireHandlingInstructionIgnoreMisfires();
                yield cronScheduleBuilder;
            }
            case "2" -> {
                //只补最近一次遗漏触发
                cronScheduleBuilder.withMisfireHandlingInstructionFireAndProceed();
                yield cronScheduleBuilder;
            }
            case "3" -> {
                //完全跳过遗漏触发
                cronScheduleBuilder.withMisfireHandlingInstructionDoNothing();
                yield cronScheduleBuilder;
            }
            default -> cronScheduleBuilder;
        };
    }
}
