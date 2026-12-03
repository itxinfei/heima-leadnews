package com.itxinfei.xftt.model.user.dtos;

import lombok.Data;

/**
 * 个人资料编辑入参（APP-F12）
 * 仅允许修改昵称、头像、性别，其余字段由服务端忽略。
 */
@Data
public class ProfileDto {

    /** 昵称 */
    private String name;

    /** 头像 URL */
    private String image;

    /** 性别：0 男 / 1 女 / 2 未知（与 ap_user.sex 对齐） */
    private Integer sex;
}
