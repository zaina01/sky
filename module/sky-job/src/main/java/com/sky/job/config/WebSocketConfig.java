package com.sky.job.config;

import com.sky.job.interceptor.StompAuthenticationInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final StompAuthenticationInterceptor stompAuthInterceptor;
   public WebSocketConfig(StompAuthenticationInterceptor stompAuthInterceptor) {
//        this.jwtHandshakeHandler = jwtHandshakeHandler;
        this.stompAuthInterceptor = stompAuthInterceptor;
    }
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws/job")
                .setAllowedOriginPatterns("*");
//                .setHandshakeHandler(jwtHandshakeHandler)
//                .addInterceptors()
        registry.addEndpoint("/ws/jobLog").setAllowedOriginPatterns("*");
    }
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // 启用简单的内存代理
        registry.enableSimpleBroker("/topic", "/queue");
        // 客户端发送消息的前缀
        registry.setApplicationDestinationPrefixes("/app");
        // 点对点消息前缀
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(stompAuthInterceptor);
//        registration.interceptors(subscriptionInterceptor);
    }
}
