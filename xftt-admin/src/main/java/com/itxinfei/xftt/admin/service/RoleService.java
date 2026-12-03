package com.itxinfei.xftt.admin.service;

import com.itxinfei.xftt.model.admin.pojos.AdRole;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;

/**
 * 角色管理（AD-F10）。
 */
public interface RoleService {

    /**
     * 全部角色
     */
    ResponseResult list();

    /**
     * 新增/修改：id 为空走新增（程序生成 id）
     */
    ResponseResult save(AdRole role);

    /**
     * 删除角色，同步清理其授权与用户绑定
     */
    ResponseResult delete(Integer id);
}
