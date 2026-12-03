package com.itxinfei.xftt.admin.service.impl;

import com.itxinfei.xftt.admin.service.MenuService;
import com.itxinfei.xftt.model.admin.pojos.AdMenu;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.mappers.admin.AdMenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 菜单管理（AD-F10）。ad_menu 无自增列，新增 id 取 max(id)+1。
 */
@Service
public class MenuServiceImpl implements MenuService {

    @Autowired
    private AdMenuMapper adMenuMapper;

    @Override
    public ResponseResult list() {
        return ResponseResult.okResult(adMenuMapper.selectAll());
    }

    @Override
    public ResponseResult save(AdMenu menu) {
        if (menu == null || menu.getName() == null || menu.getName().trim().isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "菜单名称不能为空");
        }
        if (menu.getId() == null) {
            Integer maxId = adMenuMapper.selectMaxId();
            menu.setId((maxId == null ? 0 : maxId) + 1);
            menu.setCreatedTime(new Date());
            adMenuMapper.insertSelective(menu);
        } else {
            if (adMenuMapper.selectById(menu.getId()) == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "菜单不存在");
            }
            adMenuMapper.updateByPrimaryKeySelective(menu);
        }
        return ResponseResult.okResult(AppHttpCodeEnum.SUCCESS);
    }

    @Override
    public ResponseResult delete(Integer id) {
        if (id == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }
        if (adMenuMapper.selectById(id) == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "菜单不存在");
        }
        if (adMenuMapper.countChildren(id) > 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "存在子菜单，请先删除子菜单");
        }
        adMenuMapper.deleteById(id);
        return ResponseResult.okResult(AppHttpCodeEnum.SUCCESS);
    }
}
