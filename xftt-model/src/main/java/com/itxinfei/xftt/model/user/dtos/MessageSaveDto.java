package com.itxinfei.xftt.model.user.dtos;

import lombok.Data;

/**
 * 服务间内部消息保存参数（/inner/message/save 专用，不经端侧 token/验签）。
 */
@Data
public class MessageSaveDto {

    /** 接收人 ap_user.id */
    private Long userId;

    /** 发送人 ap_user.id，系统消息可为 null */
    private Integer senderId;

    /** 消息类型，见 {@link com.itxinfei.xftt.model.user.enums.MessageType} */
    private Integer type;

    /** 正文，为空时由服务端按类型生成默认文案 */
    private String content;
}
