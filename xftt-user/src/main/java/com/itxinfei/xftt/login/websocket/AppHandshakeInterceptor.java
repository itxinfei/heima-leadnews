package com.itxinfei.xftt.login.websocket;

import com.itxinfei.xftt.utils.jwt.AppJwtUtil;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * WebSocket 握手拦截器：从 query 参数 token 解析用户身份，写入会话属性。
 * 与 AppTokenFilter 采用同一套 JWT 校验口径（result == 0 || result == -1 视为有效）。
 */
@Component
public class AppHandshakeInterceptor implements HandshakeInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AppHandshakeInterceptor.class);

    /** 会话属性名：用户 id */
    public static final String ATTR_USER_ID = "userId";

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        String token = resolveToken(request);
        if (token == null || token.isEmpty()) {
            log.warn("ws handshake rejected: token missing");
            return false;
        }
        try {
            Claims claims = AppJwtUtil.getClaimsBody(token);
            int result = AppJwtUtil.verifyToken(claims);
            if (result != 0 && result != -1) {
                log.warn("ws handshake rejected: token invalid, result={}", result);
                return false;
            }
            Object id = claims.get("id");
            if (id == null) {
                return false;
            }
            attributes.put(ATTR_USER_ID, Long.valueOf(String.valueOf(id)));
            return true;
        } catch (Exception e) {
            log.warn("ws handshake rejected: token parse error", e);
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // no-op
    }

    private String resolveToken(ServerHttpRequest request) {
        if (request instanceof ServletServerHttpRequest servletRequest) {
            return servletRequest.getServletRequest().getParameter("token");
        }
        String query = request.getURI().getQuery();
        if (query == null) {
            return null;
        }
        for (String pair : query.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0 && "token".equals(pair.substring(0, idx))) {
                return pair.substring(idx + 1);
            }
        }
        return null;
    }
}
