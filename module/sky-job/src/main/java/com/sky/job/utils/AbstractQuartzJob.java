package com.sky.job.utils;

import com.sky.base.constant.Scope;
import com.sky.base.service.LogMessage;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbstractQuartzJob implements Job {
    private static final Logger log = LoggerFactory.getLogger(AbstractQuartzJob.class);

    @Override
    public void execute(JobExecutionContext context) {
        Object o = context.getMergedJobDataMap().get("jobData");
        com.sky.job.domain.Job job = (com.sky.job.domain.Job) o;
        LogMessage logMessage = (LogMessage) context.getMergedJobDataMap().get("logMessage");
//        try {
        ScopedValue.where(Scope.CURRENT_LOG_MESSAGE,logMessage).run(()->startExecution(context, job));

//        }catch (Exception e){
//            log.error("AbstractQuartzJob.execute异常{}",e.getMessage());
//            throw  new RuntimeException(e);
//        }
    }
    protected abstract void startExecution(JobExecutionContext context, com.sky.job.domain.Job job);
}
