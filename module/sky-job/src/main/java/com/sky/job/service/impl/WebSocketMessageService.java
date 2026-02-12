package com.sky.job.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebSocketMessageService {
    private static final Logger log = LoggerFactory.getLogger(WebSocketMessageService.class);
    private final SimpMessagingTemplate messagingTemplate;
    public WebSocketMessageService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }
    public <T> void sendToDestination(String destination, T payload) {
        try {
            messagingTemplate.convertAndSend(destination, payload);
        } catch (Exception e) {
            log.error("发送消息到 {} 失败: {}", destination, e.getMessage());
        }
    }
    public <T> void sendToUserDestination(String user,String destination, T payload) {
        try {
            messagingTemplate.convertAndSendToUser(user,destination,payload);
        } catch (Exception e) {
            log.error("发送消息到 用户{},destination {} 失败: {}",user, destination, e.getMessage());
        }
    }
}
