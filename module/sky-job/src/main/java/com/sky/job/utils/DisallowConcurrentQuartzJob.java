package com.sky.job.utils;

import com.sky.base.service.LogMessage;
import com.sky.job.domain.Job;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;

@DisallowConcurrentExecution
public class DisallowConcurrentQuartzJob extends AbstractQuartzJob{
    @Override
    protected void startExecution(JobExecutionContext context, Job job, LogMessage logMessage) {
        JobInvokeUtils.invoke(job,logMessage);
    }
}
