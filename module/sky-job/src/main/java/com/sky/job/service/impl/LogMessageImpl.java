package com.sky.job.service.impl;

import com.sky.base.service.LogMessage;
import com.sky.job.domain.JobLog;
import com.sky.job.service.JobLogService;
import org.springframework.util.StringUtils;

public class LogMessageImpl implements LogMessage {
    private final StringBuilder sb = new StringBuilder();
    private JobLog jobLog;
    private JobLogService jobLogService;

    public LogMessageImpl(JobLogService jobLogService, JobLog jobLog) {
        this.jobLog = jobLog;
        this.jobLogService = jobLogService;
    }

    @Override
    public void print(String message, boolean isRefresh) {
        sb.append(message);
        if (!isRefresh && sb.length() < 300) return;
        jobLog.setJobMessage(sb.toString());
        if (jobLog.getJobLogId()==null){
            jobLogService.insertJobLog(jobLog);
        }else{
            jobLogService.updateJobLog(jobLog);
        }
    }
    @Override
    public void print(String message) {
        this.print(message, false);
    }

}


