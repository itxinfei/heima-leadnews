package com.itxinfei.xftt.admin.service;

import com.itxinfei.xftt.model.admin.pojos.AdMenu;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;

/**
 * 菜单管理（AD-F10）。
 */
public interface MenuService {

    /**
     * 全部菜单（平铺，前端组树）
     */
    ResponseResult list();

    /**
     * 新增/修改：id 为空走新增（程序生成 id）
     */
    ResponseResult save(AdMenu menu);

    /**
     * 删除（存在子菜单时拒绝）
     */
    ResponseResult delete(Integer id);
}
