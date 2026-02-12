package com.sky.job.service.impl;

import com.sky.job.domain.Job;
import com.sky.job.domain.R;
import com.sky.job.domain.WsResult;
import com.sky.job.manager.WebSocketSubscriptionManager;
import com.sky.job.service.JobService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class JobChannelService {
    private static final Logger log = LoggerFactory.getLogger(JobChannelService.class);
    public static final String TASK_TOPIC_PREFIX = "/topic/job/";
    public static final String TASK_USER_PREFIX = "/user/job/";
    private final JobService jobService;
    private final WebSocketSubscriptionManager webSocketSubscriptionManager;
    private final WebSocketMessageService messageService;

    public JobChannelService(WebSocketMessageService messageService, WebSocketSubscriptionManager webSocketSubscriptionManager,
                             JobService jobService) {
        this.messageService = messageService;
        this.webSocketSubscriptionManager = webSocketSubscriptionManager;
        this.jobService = jobService;
    }

    public void sendTaskStatus(String taskId, WsResult<?> result) {
        log.info("发送消息 任务id{},消息{}", taskId, result);
        messageService.sendToDestination(TASK_TOPIC_PREFIX + taskId, result);
    }

    public void sendTaskStatus(String taskId, String user, WsResult<?> result) {
        log.info("发送消息 任务id{},用户{},消息{}", taskId, user, result);
        messageService.sendToUserDestination(user, TASK_USER_PREFIX + taskId, result);
    }

    public void subscribeTask(String taskId, String sessionId, String subId) {
        Job currentStatus = jobService.selectJobById(Long.parseLong(taskId));
        if (currentStatus == null) {
            sendTaskStatus(sessionId, taskId, WsResult.error(taskId + " 任务不存在", ""));
            return;

        }
        // 2. 检查是否已订阅
        if (webSocketSubscriptionManager.isSessionSubscribedToTask(sessionId, TASK_TOPIC_PREFIX + taskId)) {
            log.debug("用户已订阅该任务: sessionId={}, taskId={}", sessionId, TASK_TOPIC_PREFIX + taskId);
            sendTaskStatus(sessionId, taskId, WsResult.error(taskId + " 已订阅该任务", ""));
            return;
        }
        // 3. 添加订阅
        webSocketSubscriptionManager.subscribe(sessionId, sessionId, TASK_TOPIC_PREFIX + taskId, subId);
    }
//    public void unsubscribeTask(String subId,String sessionId){
//        webSocketSubscriptionManager.unsubscribe(sessionId,sessionId,subId);
//        log.debug("用户取消订阅该任务: sessionId={}, subId={}", sessionId, subId);
//    }
}
