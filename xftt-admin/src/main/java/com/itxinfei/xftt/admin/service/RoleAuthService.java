package com.itxinfei.xftt.admin.service;

import com.itxinfei.xftt.model.common.dtos.ResponseResult;

import java.util.List;

/**
 * 角色菜单授权（AD-F10）。
 * 入参 id 统一支持 IdEncrypt 密文或明文数字（列表接口按全局契约输出密文）。
 */
public interface RoleAuthService {

    /**
     * 查询角色已授权的菜单 id 列表
     */
    ResponseResult list(String roleId);

    /**
     * 覆盖式保存角色菜单授权
     */
    ResponseResult save(String roleId, List<String> entryIds);
}
