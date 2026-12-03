package com.itxinfei.xftt.model.mappers.admin;

import com.itxinfei.xftt.model.admin.pojos.AdRole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AD-F10：角色管理。
 */
public interface AdRoleMapper {

    /**
     * 查询全部角色（按 id 升序）
     */
    List<AdRole> selectAll();

    AdRole selectById(Integer id);

    /**
     * 当前最大 id（ad_role 无自增列，新增时程序生成 id）
     */
    Integer selectMaxId();

    int insertSelective(AdRole record);

    int updateByPrimaryKeySelective(AdRole record);

    int deleteById(Integer id);

    /**
     * 删除角色时同步清理其授权（ad_role_auth）
     */
    int deleteAuthByRoleId(Integer roleId);

    /**
     * 删除角色时同步清理用户绑定（ad_user_role）
     */
    int deleteUserRolesByRoleId(Integer roleId);

    /**
     * 统计绑定该角色的用户数（删除前提示）
     */
    int countUserRoles(Integer roleId);
}
