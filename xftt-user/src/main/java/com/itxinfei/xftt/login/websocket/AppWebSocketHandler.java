package com.itxinfei.xftt.login.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * APP WebSocket 端点处理器：连接生命周期管理 + 心跳。
 * 消息内容由服务端主动推送（见 WebSocketSessionManager#push），客户端仅发心跳 "ping"。
 */
@Component
public class AppWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(AppWebSocketHandler.class);

    @Autowired
    private WebSocketSessionManager sessionManager;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = resolveUserId(session);
        if (userId == null) {
            closeQuietly(session);
            return;
        }
        sessionManager.register(userId, session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String payload = message.getPayload();
        if ("ping".equals(payload)) {
            try {
                synchronized (session) {
                    session.sendMessage(new TextMessage("pong"));
                }
            } catch (Exception e) {
                log.warn("ws pong failed, sessionId={}", session.getId(), e);
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = resolveUserId(session);
        if (userId != null) {
            sessionManager.unregister(userId, session);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        Long userId = resolveUserId(session);
        if (userId != null) {
            sessionManager.unregister(userId, session);
        }
        closeQuietly(session);
    }

    private Long resolveUserId(WebSocketSession session) {
        Object userId = session.getAttributes().get(AppHandshakeInterceptor.ATTR_USER_ID);
        return userId == null ? null : Long.valueOf(String.valueOf(userId));
    }

    private void closeQuietly(WebSocketSession session) {
        try {
            if (session.isOpen()) {
                session.close(CloseStatus.NOT_ACCEPTABLE);
            }
        } catch (Exception e) {
            log.warn("ws close failed, sessionId={}", session.getId(), e);
        }
    }
}
