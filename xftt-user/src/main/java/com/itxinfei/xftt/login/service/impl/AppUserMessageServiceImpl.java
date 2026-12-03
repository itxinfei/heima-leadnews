package com.itxinfei.xftt.login.service.impl;

import com.itxinfei.xftt.common.zookeeper.sequence.Sequences;
import com.itxinfei.xftt.login.websocket.WebSocketSessionManager;
import com.itxinfei.xftt.login.service.AppUserMessageService;
import com.itxinfei.xftt.model.common.dtos.PageResponseResult;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.mappers.app.ApUserMapper;
import com.itxinfei.xftt.model.mappers.app.ApUserMessageMapper;
import com.itxinfei.xftt.model.user.enums.MessageType;
import com.itxinfei.xftt.model.user.pojos.ApUser;
import com.itxinfei.xftt.model.user.pojos.ApUserMessage;
import com.itxinfei.xftt.utils.threadlocal.AppThreadLocalUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * APP 用户消息实现：写库 + WebSocket 推送。
 */
@Service
public class AppUserMessageServiceImpl implements AppUserMessageService {

    private static final Logger log = LoggerFactory.getLogger(AppUserMessageServiceImpl.class);

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;

    @Autowired
    private ApUserMessageMapper apUserMessageMapper;

    @Autowired
    private ApUserMapper apUserMapper;

    @Autowired
    private Sequences sequences;

    @Autowired
    private WebSocketSessionManager sessionManager;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void saveMessage(Long userId, Integer senderId, Integer type, String content) {
        if (userId == null || type == null) {
            return;
        }
        ApUserMessage message = new ApUserMessage();
        Long id = sequences.sequenceApUserMessage();
        if (id == null) {
            log.error("generate message id failed, skip. userId={}, type={}", userId, type);
            return;
        }
        message.setId(id.intValue());
        message.setUserId(userId);
        message.setSenderId(senderId);
        if (senderId != null) {
            ApUser sender = apUserMapper.selectById(senderId);
            if (sender != null) {
                message.setSenderName(sender.getName());
            }
        }
        message.setType(type);
        message.setContent(StringUtils.isNotBlank(content) ? content : defaultContent(type, message.getSenderName()));
        message.setIsRead(false);
        message.setCreatedTime(new Date());
        apUserMessageMapper.insertSelective(message);
        push(message);
    }

    @Override
    public ResponseResult list(Integer page, Integer size) {
        ApUser user = AppThreadLocalUtils.getUser();
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        int[] ps = normalize(page, size);
        List<ApUserMessage> rows = apUserMessageMapper.selectPageByUserId(user.getId(),
                (ps[0] - 1) * ps[1], ps[1]);
        int total = apUserMessageMapper.countByUserId(user.getId());
        PageResponseResult result = new PageResponseResult(ps[0], ps[1], total);
        result.setData(rows);
        return result;
    }

    @Override
    public ResponseResult unreadCount() {
        ApUser user = AppThreadLocalUtils.getUser();
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        return ResponseResult.okResult(Collections.singletonMap("unread_count",
                apUserMessageMapper.countUnreadByUserId(user.getId())));
    }

    @Override
    public ResponseResult readAll() {
        ApUser user = AppThreadLocalUtils.getUser();
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        apUserMessageMapper.readAllByUserId(user.getId());
        return ResponseResult.okResult(null);
    }

    /** 推送给接收人的在线连接；未在线则仅落库，由端上拉取 */
    private void push(ApUserMessage message) {
        try {
            String payload = objectMapper.writeValueAsString(message);
            int ok = sessionManager.push(message.getUserId(), payload);
            if (ok > 0) {
                log.info("message pushed, userId={}, type={}, connections={}", message.getUserId(), message.getType(), ok);
            }
        } catch (Exception e) {
            log.warn("message push failed, userId={}, type={}", message.getUserId(), message.getType(), e);
        }
    }

    /** 无自定义正文时的默认文案（口径统一在服务端，端上只展示） */
    private String defaultContent(int type, String senderName) {
        String who = StringUtils.isBlank(senderName) ? "系统" : senderName;
        switch (type) {
            case MessageType.FOLLOW:
                return who + " 关注了你";
            case MessageType.CANCEL_FOLLOW:
                return who + " 取消了对你的关注";
            case MessageType.LIKE_ARTICLE:
                return who + " 赞了你的文章";
            case MessageType.CANCEL_LIKE_ARTICLE:
                return who + " 取消了对你文章的赞";
            case MessageType.COLLECT_ARTICLE:
                return who + " 收藏了你的文章";
            case MessageType.COMMENT_NOTICE:
                return who + " 评论了你的文章";
            case MessageType.REAL_NAME_PASS:
                return "恭喜，实名认证已通过";
            case MessageType.REAL_NAME_FAIL:
                return "很遗憾，实名认证未通过";
            case MessageType.MEDIA_CONGRATS:
                return "祝贺你成为心飞头条自媒体人";
            default:
                return who + " 发来一条消息";
        }
    }

    /** 分页参数归一：page<1 取 1，size<1 取 10，size 上限 100 */
    private int[] normalize(Integer page, Integer size) {
        int p = (page == null || page < 1) ? DEFAULT_PAGE : page;
        int s = (size == null || size < 1) ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        return new int[]{p, s};
    }
}
