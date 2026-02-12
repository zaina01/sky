package com.sky.job.service.impl;

import com.sky.job.domain.Job;
import com.sky.job.domain.WsResult;
import com.sky.job.manager.WebSocketSubscriptionManager;
import org.springframework.stereotype.Service;

@Service
public class JobChangeService {
    private final WebSocketSubscriptionManager webSocketSubscriptionManager;
    private final JobChannelService jobChannelService;

    public JobChangeService(WebSocketSubscriptionManager webSocketSubscriptionManager, JobChannelService jobChannelService) {
        this.webSocketSubscriptionManager = webSocketSubscriptionManager;
        this.jobChannelService = jobChannelService;
    }

    public void statusChange(Job job) {
        String taskId = job.getJobId().toString();
        if (!webSocketSubscriptionManager.hasSubscribersForTask(JobChannelService.TASK_TOPIC_PREFIX+taskId))return;
        jobChannelService.sendTaskStatus(taskId, WsResult.ok(job,"update"));
    }
}
