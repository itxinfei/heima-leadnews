package com.itxinfei.xftt.login.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket 会话注册表：按用户聚合（同一用户多端在线）。
 * APP-F15 消息推送的唯一出口。
 */
@Component
public class WebSocketSessionManager {

    private static final Logger log = LoggerFactory.getLogger(WebSocketSessionManager.class);

    private final ConcurrentHashMap<Long, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();

    public void register(Long userId, WebSocketSession session) {
        sessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(session);
        log.info("ws registered, userId={}, sessionId={}", userId, session.getId());
    }

    public void unregister(Long userId, WebSocketSession session) {
        Set<WebSocketSession> set = sessions.get(userId);
        if (set != null) {
            set.remove(session);
            if (set.isEmpty()) {
                sessions.remove(userId, set);
            }
        }
        log.info("ws unregistered, userId={}, sessionId={}", userId, session.getId());
    }

    /**
     * 向指定用户的所有在线连接推送文本消息。
     *
     * @return 实际推送成功的连接数
     */
    public int push(Long userId, String payload) {
        Set<WebSocketSession> set = sessions.get(userId);
        if (set == null || set.isEmpty()) {
            return 0;
        }
        int ok = 0;
        for (WebSocketSession session : set) {
            if (!session.isOpen()) {
                set.remove(session);
                continue;
            }
            try {
                synchronized (session) {
                    session.sendMessage(new org.springframework.web.socket.TextMessage(payload));
                }
                ok++;
            } catch (IOException e) {
                log.warn("ws push failed, userId={}, sessionId={}", userId, session.getId(), e);
                set.remove(session);
            }
        }
        if (set.isEmpty()) {
            sessions.remove(userId, set);
        }
        return ok;
    }

    /** 当前在线连接总数 */
    public int onlineCount() {
        return sessions.values().stream().mapToInt(Set::size).sum();
    }
}
