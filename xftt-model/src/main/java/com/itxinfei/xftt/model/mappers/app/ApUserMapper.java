package com.itxinfei.xftt.model.mappers.app;

import com.itxinfei.xftt.model.admin.dtos.AuthUserItem;
import com.itxinfei.xftt.model.user.pojos.ApUser;

import java.util.List;

public interface ApUserMapper {
    ApUser selectById(Integer id);

    ApUser selectByApPhone(String phone);

    /** 资料编辑（APP-F12）：仅更新昵称/头像/性别 */
    int updateProfile(ApUser user);

    /** AD-F09：实名认证列表（status 为空查全部） */
    List<AuthUserItem> selectAuthList(Integer status, Integer offset, Integer size);

    /** AD-F09：实名认证列表总数 */
    int countAuth(Integer status);

    /** AD-F09：更新认证状态（2 通过 / 3 驳回） */
    int updateCertification(Integer id, Integer status);

    /** APP-F12：读取当前认证状态（0/1/2/3，可为 null） */
    Integer selectCertificationById(Integer id);
}