package com.itxinfei.xftt.model.user.pojos;

import lombok.Data;

@Data
public class ApUser {
    private Long id;
    private String salt;
    private String name;
    private String password;
    private String phone;
    private String image;
    /** 性别：0 男 / 1 女 / 2 未知（与 ap_user.sex tinyint 对齐） */
    private Integer sex;
    /** 实名认证状态：0 未认证 / 1 待审核 / 2 已通过 / 3 已驳回（与 AD-F09 对齐） */
    private Integer isCertification;
    private Boolean isIdentityAuthentication;
    private Boolean status;
    private int flag;
}