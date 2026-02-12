package com.sky.job.listener;

import com.sky.job.manager.WebSocketSubscriptionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationListener;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionUnsubscribeEvent;

@Component
public class UnsubscribeEventListener implements ApplicationListener<SessionUnsubscribeEvent> {
    private static final Logger log = LoggerFactory.getLogger(UnsubscribeEventListener.class);
    private final WebSocketSubscriptionManager webSocketSubscriptionManager;

    public UnsubscribeEventListener(WebSocketSubscriptionManager webSocketSubscriptionManager) {
        this.webSocketSubscriptionManager = webSocketSubscriptionManager;
    }

    @Override
    public void onApplicationEvent(SessionUnsubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        SimpMessageType messageType = headerAccessor.getMessageType();
        if (messageType == SimpMessageType.UNSUBSCRIBE) {
            String sessionId = headerAccessor.getSessionId();
            String subId = headerAccessor.getSubscriptionId();
            webSocketSubscriptionManager.unsubscribe(sessionId,subId);
        }
    }
}
