package com.sky.job.listener;

import com.sky.job.service.impl.JobChannelService;
import com.sky.job.service.impl.JobLogChannelService;
import com.sky.job.utils.WebSocketUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationListener;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
@Component
public class SubscribeEventListener implements ApplicationListener<SessionSubscribeEvent> {
    private static final Logger log = LoggerFactory.getLogger(SubscribeEventListener.class);
    private final JobChannelService jobChannelService;
    private final JobLogChannelService jobLogChannelService;
    public SubscribeEventListener(JobChannelService jobChannelService, JobLogChannelService jobLogChannelService) {
        this.jobChannelService = jobChannelService;
        this.jobLogChannelService = jobLogChannelService;
    }
    @Override
    public void onApplicationEvent(SessionSubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        SimpMessageType messageType = headerAccessor.getMessageType();
        if (messageType == SimpMessageType.SUBSCRIBE) {
            String sessionId = headerAccessor.getSessionId();
            String destination = headerAccessor.getDestination();
            String topicName = WebSocketUtils.getTopicName(destination);
            String topicPath = WebSocketUtils.getTopicPath(destination)+"/";
            String subscriptionId = headerAccessor.getSubscriptionId();
            switch (topicPath){
                case JobChannelService.TASK_TOPIC_PREFIX-> jobChannelService.subscribeTask(topicName,sessionId,subscriptionId);
                case JobLogChannelService.TASK_TOPIC_PREFIX -> jobLogChannelService.subscribeTask(topicName,sessionId,subscriptionId);
                default -> log.warn("未知的订阅类型 topicPath:{},topicName:{}", topicPath, topicName);
            }

        }

    }
}
