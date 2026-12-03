package com.itxinfei.xftt.model.mappers.admin;

import com.itxinfei.xftt.model.admin.pojos.AdRoleAuth;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AD-F10：角色-菜单授权（ad_role_auth）。
 * type=1 表示菜单权限，entry_id 关联 ad_menu.id。
 */
public interface AdRoleAuthMapper {

    /**
     * 查询某角色已授权的 entry_id 列表
     */
    List<Integer> selectEntryIds(@Param("roleId") Integer roleId, @Param("type") Boolean type);

    /**
     * 清空某角色的指定类型授权（保存前覆盖式重写）
     */
    int deleteByRoleIdAndType(@Param("roleId") Integer roleId, @Param("type") Boolean type);

    /**
     * 当前最大 id（ad_role_auth 无自增列，新增时程序生成 id）
     */
    Integer selectMaxId();

    /**
     * 批量写入授权（调用方负责生成 id）
     */
    int batchInsert(@Param("records") List<AdRoleAuth> records);
}
