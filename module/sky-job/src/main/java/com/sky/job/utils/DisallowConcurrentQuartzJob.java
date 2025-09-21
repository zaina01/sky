package com.sky.job.utils;

import com.sky.base.service.LogMessage;
import com.sky.job.domain.Job;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

@DisallowConcurrentExecution
public class DisallowConcurrentQuartzJob extends AbstractQuartzJob{
    @Override
    protected void startExecution(JobExecutionContext context, Job job, LogMessage logMessage) throws JobExecutionException {
        JobInvokeUtils.invoke(job,logMessage);
    }
}
