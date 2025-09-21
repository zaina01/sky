package com.sky.job.utils;

import com.sky.base.service.LogMessage;
import com.sky.job.domain.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

public class DefaultQuartzJob extends AbstractQuartzJob{
    @Override
    protected void startExecution(JobExecutionContext context, Job job, LogMessage logMessage) throws JobExecutionException {
        JobInvokeUtils.invoke(job,logMessage);
    }
}
