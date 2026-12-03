package com.itxinfei.xftt.model.user.pojos;

import lombok.Data;

import java.util.Date;

@Data
public class ApUserChannel {
    private Integer id;
    /** 频道 id（ad_channel.id）：全站统一明文小整数，与频道列表口径一致 */
    private Integer channelId;
    private Integer userId;
    private String name;
    private Short ord;
    private Date createdTime;
}