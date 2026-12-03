package com.itxinfei.xftt.model.admin.dtos;

import lombok.Data;

/**
 * 实名认证审核列表项（AD-F09）：仅暴露必要字段，避免输出 password/salt。
 */
@Data
public class AuthUserItem {
    private Integer id;
    private String name;
    private String phone;
    /** 认证状态：0 未认证 / 1 待审核 / 2 已通过 / 3 已驳回 */
    private Integer isCertification;
}
