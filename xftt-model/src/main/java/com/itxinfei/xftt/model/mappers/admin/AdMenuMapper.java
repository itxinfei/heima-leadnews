package com.itxinfei.xftt.model.mappers.admin;

import com.itxinfei.xftt.model.admin.pojos.AdMenu;

import java.util.List;

/**
 * AD-F10：菜单管理。
 */
public interface AdMenuMapper {

    /**
     * 查询全部菜单（按 id 升序，前端自行组树）
     */
    List<AdMenu> selectAll();

    AdMenu selectById(Integer id);

    /**
     * 当前最大 id（ad_menu 无自增列，新增时程序生成 id）
     */
    Integer selectMaxId();

    /**
     * 统计以该菜单为父级的子菜单数（删除前校验）
     */
    int countChildren(Integer parentId);

    int insertSelective(AdMenu record);

    int updateByPrimaryKeySelective(AdMenu record);

    int deleteById(Integer id);
}
