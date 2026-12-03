package com.itxinfei.xftt.model.user.dtos;

import lombok.Data;

/**
 * 实名认证提交入参（APP-F12）
 * 状态机：0/未认证、3/已驳回 可提交；提交后 is_certification=1（待审核，由 AD-F09 审核为 2/3）。
 */
@Data
public class CertificationDto {

    /** 真实姓名 */
    private String name;

    /** 身份证号（18 位，末位可为 X） */
    private String idCard;
}
