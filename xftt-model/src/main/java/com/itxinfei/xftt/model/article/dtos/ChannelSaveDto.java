package com.itxinfei.xftt.model.article.dtos;

import lombok.Data;

/**
 * APP-F21：用户频道偏好保存项（全量覆盖提交）。
 * channelId 为 ad_channel.id，与频道列表同口径，使用明文整数。
 */
@Data
public class ChannelSaveDto {

    /** 频道 id（ad_channel.id） */
    private Integer channelId;

    /** 频道名称（冗余存储，便于展示） */
    private String name;

    /** 排序值，越小越靠前 */
    private Integer ord;
}
