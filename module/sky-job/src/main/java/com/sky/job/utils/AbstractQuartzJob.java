package com.sky.job.utils;

import com.sky.base.service.LogMessage;
import com.sky.job.domain.JobLog;
import com.sky.job.service.JobLogService;
import com.sky.job.service.impl.LogMessageImpl;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

public abstract class AbstractQuartzJob implements Job {

    private static final ThreadLocal<LocalDateTime> threadLocal =new ThreadLocal<>();
    private static final Logger log = LoggerFactory.getLogger(AbstractQuartzJob.class);

    protected void before() {
        LocalDateTime now = LocalDateTime.now();
        threadLocal.set(now);
    }
    protected void after(com.sky.job.domain.Job job, Exception e,JobLog jobLog, LogMessage logMessage) {
        LocalDateTime localDateTime = threadLocal.get();
        threadLocal.remove();
        jobLog.setStartTime(localDateTime);
        jobLog.setStopTime(LocalDateTime.now());
        if (e != null) {
            log.error(e.getMessage());
            jobLog.setStatus("1");
            logMessage.print(e.getMessage());
        }else {
            jobLog.setStatus("0");
            logMessage.print("",true);
        }

    }
    @Override
    public void execute(JobExecutionContext context) {
        Object o = context.getMergedJobDataMap().get("jobData");
        com.sky.job.domain.Job job = (com.sky.job.domain.Job) o;
        JobLogService jobLogService = SpringContextHolder.getBean(JobLogService.class);
        JobLog jobLog = new JobLog();
        jobLog.setJobId(job.getJobId());
        jobLog.setStatus("2");
        jobLog.setJobName(job.getJobName());
        LogMessage logMessage = new LogMessageImpl(jobLogService,jobLog);
        try {
            before();
            startExecution(context, job, logMessage);
            after(job,null,jobLog,logMessage);
        }catch (Exception e){
            after(job,e,jobLog,logMessage);
        }
    }
    protected abstract void startExecution(JobExecutionContext context, com.sky.job.domain.Job job,LogMessage logMessage) throws JobExecutionException;
}
