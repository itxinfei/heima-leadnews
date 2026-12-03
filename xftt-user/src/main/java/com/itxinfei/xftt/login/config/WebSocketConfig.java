package com.itxinfei.xftt.login.config;

import com.itxinfei.xftt.login.websocket.AppHandshakeInterceptor;
import com.itxinfei.xftt.login.websocket.AppWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket 端点注册：/ws（token 走 query 参数，便于客户端与网关透传）。
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Autowired
    private AppWebSocketHandler appWebSocketHandler;

    @Autowired
    private AppHandshakeInterceptor appHandshakeInterceptor;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(appWebSocketHandler, "/ws")
                .addInterceptors(appHandshakeInterceptor)
                .setAllowedOriginPatterns("*");
    }
}
