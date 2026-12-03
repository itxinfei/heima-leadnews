package com.itxinfei.xftt.model.user.enums;

/**
 * APP 用户消息类型常量（对应 ap_user_message.type）。
 * 口径唯一来源：与 xftt.sql 中 ap_user_message.type 注释保持一致。
 */
public class MessageType {

    /** 关注 */
    public static final int FOLLOW = 0;
    /** 取消关注 */
    public static final int CANCEL_FOLLOW = 1;
    /** 点赞文章 */
    public static final int LIKE_ARTICLE = 2;
    /** 取消点赞文章 */
    public static final int CANCEL_LIKE_ARTICLE = 3;
    /** 转发文章 */
    public static final int FORWARD_ARTICLE = 4;
    /** 收藏文章 */
    public static final int COLLECT_ARTICLE = 5;
    /** 点赞评论 */
    public static final int LIKE_COMMENT = 6;
    /** 审核通过评论 */
    public static final int AUDIT_PASS_COMMENT = 7;
    /** 私信通知 */
    public static final int PRIVATE_MESSAGE = 8;
    /** 评论通知 */
    public static final int COMMENT_NOTICE = 9;
    /** 分享通知 */
    public static final int SHARE_NOTICE = 10;
    /** 身份证审核通过 */
    public static final int ID_CARD_AUDIT_PASS = 100;
    /** 身份证审核拒绝 */
    public static final int ID_CARD_AUDIT_REJECT = 101;
    /** 实名认证通过 */
    public static final int REAL_NAME_PASS = 102;
    /** 实名认证失败 */
    public static final int REAL_NAME_FAIL = 103;
    /** 自媒体人祝贺 */
    public static final int MEDIA_CONGRATS = 104;
    /** 异常登录通知 */
    public static final int ABNORMAL_LOGIN = 105;
    /** 反馈回复 */
    public static final int FEEDBACK_REPLY = 106;
    /** 转发通知 */
    public static final int FORWARD_NOTICE = 107;

    private MessageType() {
    }
}
