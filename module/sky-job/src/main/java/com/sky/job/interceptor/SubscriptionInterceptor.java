package com.sky.job.interceptor;

import com.sky.job.manager.WebSocketSubscriptionManager;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionInterceptor  implements ChannelInterceptor {
    private final WebSocketSubscriptionManager  webSocketSubscriptionManager;

    public SubscriptionInterceptor(WebSocketSubscriptionManager webSocketSubscriptionManager) {
        this.webSocketSubscriptionManager = webSocketSubscriptionManager;
    }
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        return message;
    }
}
