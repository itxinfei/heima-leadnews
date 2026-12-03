package com.itxinfei.xftt.login.service;

import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.user.dtos.CertificationDto;
import com.itxinfei.xftt.model.user.dtos.CollectionDto;
import com.itxinfei.xftt.model.user.dtos.ProfileDto;

/**
 * 用户中心（BE-F03）：关注/粉丝/收藏分页；收藏上报（APP-F10）与统计（APP-F09）
 */
public interface AppUserCenterService {

    ResponseResult follows(Integer page, Integer size);

    ResponseResult fans(Integer page, Integer size);

    ResponseResult collections(Integer page, Integer size);

    /** 收藏 / 取消收藏（APP-F10） */
    ResponseResult collection(CollectionDto dto);

    /** 用户中心统计：关注数 / 粉丝数 / 收藏数（APP-F09） */
    ResponseResult userCenter();

    /** 资料编辑：昵称/头像/性别（APP-F12） */
    ResponseResult updateProfile(ProfileDto dto);

    /**
     * 实名认证提交（APP-F12）：提交后 is_certification=1（待审核），由 AD-F09 审核为 2 通过 / 3 驳回。
     * 已提交未审（1）不可重复提交；已通过（2）直接提示。
     */
    ResponseResult submitCertification(CertificationDto dto);
}
