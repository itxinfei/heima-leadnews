package com.itxinfei.xftt.admin.service;

import com.itxinfei.xftt.model.admin.dtos.AuthReviewDto;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;

/**
 * 实名认证审核（AD-F09）
 */
public interface UserAuthService {

    /**
     * 认证列表：status 为空查全部；0 未认证 / 1 待审核 / 2 已通过 / 3 已驳回
     */
    ResponseResult list(Integer status, Integer page, Integer size);

    /**
     * 审核操作：status=2 通过，status=3 驳回（msg 为驳回原因）
     */
    ResponseResult review(AuthReviewDto dto);
}
