package com.sky.job.service.impl;

import com.open.request.json.Json;
import com.sky.base.service.LogMessage;
import com.sky.job.domain.JobLog;
import com.sky.job.notify.domain.BaseResult;
import com.sky.job.service.JobLogService;
import com.sky.job.utils.MessageNotifyUtils;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class LogMessageImpl implements LogMessage {
    private final StringBuffer sb = new StringBuffer();
    private final JobLog jobLog;
    private final JobLogService jobLogService;

    public LogMessageImpl(JobLogService jobLogService, JobLog jobLog) {
        this.jobLog = jobLog;
        this.jobLogService = jobLogService;
    }

    @Override
    public void print(String message, boolean isRefresh) {
        synchronized (this.jobLog) {
            sb.append(message);
            if (isRefresh || message.contains("\n")) {
                jobLog.setJobMessage(sb.toString());
                if (jobLog.getJobLogId() == null) {
                    jobLogService.insertJobLog(jobLog);
                } else {
                    jobLogService.updateJobLog(jobLog);
                }
            }
        }
    }

    @Override
    public void refresh() {
        jobLog.setJobMessage(sb.toString());
        if (jobLog.getJobLogId() == null) {
            jobLogService.insertJobLog(jobLog);
        } else {
            jobLogService.updateJobLog(jobLog);
        }
    }

    @Override
    public void print(String message) {
        this.print(message, false);
    }

    @Override
    public void pushMessage(String title) {
        this.pushMessage(title,sb.toString());
    }

    @Override
    public void pushMessage(String title,String text) {
        CompletableFuture<List<String>> listCompletableFuture = MessageNotifyUtils.sendAllMessageNotify(title, text);
        listCompletableFuture.thenAccept(list -> list.forEach(this::println));
    }
}


