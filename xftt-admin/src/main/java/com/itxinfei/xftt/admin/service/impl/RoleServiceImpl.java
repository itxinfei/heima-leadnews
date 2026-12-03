package com.itxinfei.xftt.admin.service.impl;

import com.itxinfei.xftt.admin.service.RoleService;
import com.itxinfei.xftt.model.admin.pojos.AdRole;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.mappers.admin.AdRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 角色管理（AD-F10）。ad_role 无自增列，新增 id 取 max(id)+1；
 * 删除角色时同步清理 ad_role_auth / ad_user_role 关联数据。
 */
@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private AdRoleMapper adRoleMapper;

    @Override
    public ResponseResult list() {
        return ResponseResult.okResult(adRoleMapper.selectAll());
    }

    @Override
    public ResponseResult save(AdRole role) {
        if (role == null || role.getName() == null || role.getName().trim().isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "角色名称不能为空");
        }
        if (role.getId() == null) {
            Integer maxId = adRoleMapper.selectMaxId();
            role.setId((maxId == null ? 0 : maxId) + 1);
            role.setCreatedTime(new Date());
            adRoleMapper.insertSelective(role);
        } else {
            if (adRoleMapper.selectById(role.getId()) == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "角色不存在");
            }
            adRoleMapper.updateByPrimaryKeySelective(role);
        }
        return ResponseResult.okResult(AppHttpCodeEnum.SUCCESS);
    }

    @Override
    public ResponseResult delete(Integer id) {
        if (id == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }
        if (adRoleMapper.selectById(id) == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "角色不存在");
        }
        adRoleMapper.deleteAuthByRoleId(id);
        adRoleMapper.deleteUserRolesByRoleId(id);
        adRoleMapper.deleteById(id);
        return ResponseResult.okResult(AppHttpCodeEnum.SUCCESS);
    }
}
