package com.itxinfei.xftt.login.service;

import com.itxinfei.xftt.model.common.dtos.ResponseResult;

/**
 * APP 用户消息（ap_user_message）读写与实时推送。
 */
public interface AppUserMessageService {

    /**
     * 保存一条消息并推送给接收人（在线时）。
     *
     * @param userId    接收人 ap_user.id
     * @param senderId  发送人 ap_user.id，可为 null（系统消息）
     * @param type      见 {@link com.itxinfei.xftt.model.user.enums.MessageType}
     * @param content   正文，为空时按类型生成默认文案
     */
    void saveMessage(Long userId, Integer senderId, Integer type, String content);

    /** 当前登录用户的消息分页 */
    ResponseResult list(Integer page, Integer size);

    /** 当前登录用户的未读数 */
    ResponseResult unreadCount();

    /** 当前登录用户全部标记已读 */
    ResponseResult readAll();
}
