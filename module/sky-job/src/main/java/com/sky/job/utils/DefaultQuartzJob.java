package com.sky.job.utils;

import com.sky.base.service.LogMessage;
import com.sky.job.domain.Job;
import org.quartz.JobExecutionContext;

public class DefaultQuartzJob extends AbstractQuartzJob{
    @Override
    protected void startExecution(JobExecutionContext context, Job job, LogMessage logMessage) {
        JobInvokeUtils.invoke(job,logMessage);
    }
}
