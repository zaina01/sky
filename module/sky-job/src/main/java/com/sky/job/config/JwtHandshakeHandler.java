package com.sky.job.config;

import com.sky.job.utils.JwtTokenUtil;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;

@Component
public class JwtHandshakeHandler extends DefaultHandshakeHandler {
    private final JwtTokenUtil jwtTokenUtil;

    public JwtHandshakeHandler(JwtTokenUtil jwtTokenUtil) {
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @Override
    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler, Map<String, Object> attributes) {
        String token = extractToken(request);
        if (token == null) {
            // 认证失败
            logger.warn("WebSocket认证失败");
            return () -> "anonymous";
        }
        String username;
        try {
            username = jwtTokenUtil.getUsernameFromToken(token);
        } catch (ExpiredJwtException e) {
//                logger.warn("JWT Token 已过期");
            return () -> "anonymous";
        } catch (JwtException e) {
//                logger.warn("JWT Token 无效");
            return () -> "anonymous";
        }
        // 验证token
        return () -> username;
    }

    private String extractToken(ServerHttpRequest request) {
        // 从header获取
        String bearerToken = request.getHeaders().getFirst("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

}
