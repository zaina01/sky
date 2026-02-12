package com.sky.job.service.impl;

import com.sky.job.domain.WsResult;
import com.sky.job.manager.WebSocketSubscriptionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class JobLogChannelService {
    private static final Logger log = LoggerFactory.getLogger(JobLogChannelService.class);
    public static final String TASK_TOPIC_PREFIX = "/topic/jobLog/";
    public static final String TASK_USER_PREFIX = "/user/jobLog/";
    private final WebSocketSubscriptionManager webSocketSubscriptionManager;
    private final WebSocketMessageService messageService;
    public JobLogChannelService(WebSocketMessageService messageService, WebSocketSubscriptionManager webSocketSubscriptionManager) {
        this.messageService = messageService;
        this.webSocketSubscriptionManager = webSocketSubscriptionManager;
    }
    public void sendTaskStatus(String taskId,  WsResult<?> result) {
        log.info("发送消息 任务id{},消息{}",taskId,result);
        messageService.sendToDestination(TASK_TOPIC_PREFIX+taskId,result);
    }
    public void sendTaskStatus(String taskId,String user, WsResult<?> result) {
        log.info("发送消息 任务id{},用户{},消息{}",taskId,user,result);
        messageService.sendToUserDestination(user,TASK_USER_PREFIX+taskId,result);
    }
    public void subscribeTask(String logId,String sessionId,String subId){
        //  检查是否已订阅
        if (webSocketSubscriptionManager.isSessionSubscribedToTask(sessionId, TASK_TOPIC_PREFIX+logId)) {
            log.debug("用户已订阅该日志: sessionId={}, logId={}", sessionId, TASK_TOPIC_PREFIX+logId);
            sendTaskStatus( logId,sessionId, WsResult.error(logId+" 已订阅该日志",""));
            return;
        }
        //  添加订阅
        webSocketSubscriptionManager.subscribe(sessionId,sessionId, TASK_TOPIC_PREFIX+logId,subId);
    }
}
