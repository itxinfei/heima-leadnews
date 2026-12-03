package com.itxinfei.xftt.model.admin.dtos;

import lombok.Data;

/**
 * 实名认证审核入参（AD-F09）。
 * id 为 ap_user.id；status：2=审核通过，3=审核驳回；msg 为驳回原因（通过时可空）。
 */
@Data
public class AuthReviewDto {
    private Integer id;
    /** 2 通过 / 3 驳回 */
    private Integer status;
    private String msg;
}
