package com.itxinfei.xftt.common.web.inner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 服务间消息通知客户端：调用 user 服务的内部接口 /inner/message/save。
 * 内部调用不携带端侧 token/sign；失败只记日志，不影响主流程（关注/点赞/评论）。
 */
@Component
public class InnerMessageClient {

    private static final Logger log = LoggerFactory.getLogger(InnerMessageClient.class);

    @Value("${xftt.service.user-url:http://127.0.0.1:9005}")
    private String userUrl;

    @Autowired
    private ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(1))
            .build();

    /**
     * 发送一条用户消息给 user 服务落库并实时推送。
     *
     * @param userId    接收人 ap_user.id
     * @param senderId  触发人 ap_user.id，可为 null
     * @param type      见 MessageType
     * @param content   正文，为空时由 user 服务按类型生成默认文案
     */
    public void save(Long userId, Integer senderId, Integer type, String content) {
        if (userId == null || type == null) {
            return;
        }
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("user_id", userId);
            body.put("sender_id", senderId);
            body.put("type", type);
            body.put("content", content);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(userUrl + "/inner/message/save"))
                    .timeout(Duration.ofSeconds(3))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                log.warn("inner message save status={} userId={} senderId={} type={}",
                        response.statusCode(), userId, senderId, type);
            }
        } catch (Exception e) {
            log.warn("inner message save failed userId={} senderId={} type={}", userId, senderId, type, e);
        }
    }
}
