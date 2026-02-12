package com.sky.job.service.impl;

import com.sky.job.domain.JobLog;
import com.sky.job.domain.WsResult;
import com.sky.job.manager.WebSocketSubscriptionManager;
import org.springframework.stereotype.Service;

@Service
public class JobLogChangeService {
    private final WebSocketSubscriptionManager webSocketSubscriptionManager;
    private final JobLogChannelService jobLogChannelService;
    public JobLogChangeService(WebSocketSubscriptionManager webSocketSubscriptionManager, JobLogChannelService jobLogChannelService) {
        this.webSocketSubscriptionManager = webSocketSubscriptionManager;
        this.jobLogChannelService = jobLogChannelService;
    }

    public void statusChange(JobLog jobLog) {
        String taskId = jobLog.getJobId().toString();
        if (webSocketSubscriptionManager.hasSubscribersForTask(JobLogChannelService.TASK_TOPIC_PREFIX+taskId)){
            jobLogChannelService.sendTaskStatus(taskId, WsResult.ok(jobLog,"update"));
        }
        messageChange(jobLog);
    }
    public void messageChange(JobLog jobLog) {
        String taskId = jobLog.getJobLogId().toString();
        if (webSocketSubscriptionManager.hasSubscribersForTask(JobLogChannelService.TASK_TOPIC_PREFIX+taskId)){
            jobLogChannelService.sendTaskStatus(taskId, WsResult.ok(jobLog,"update"));
        }
    }
    public void addStatusChange(JobLog jobLog) {
        String taskId = jobLog.getJobId().toString();
        if (!webSocketSubscriptionManager.hasSubscribersForTask(JobLogChannelService.TASK_TOPIC_PREFIX+taskId))return;
        jobLogChannelService.sendTaskStatus(taskId, WsResult.ok(jobLog,"insert"));
    }
}
