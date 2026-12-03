package com.itxinfei.xftt.admin.service.impl;

import com.itxinfei.xftt.admin.service.RoleAuthService;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.admin.pojos.AdRoleAuth;
import com.itxinfei.xftt.model.mappers.admin.AdRoleAuthMapper;
import com.itxinfei.xftt.utils.common.IdsUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 角色菜单授权（AD-F10）。
 * type=1 为菜单权限，保存采用「先清空再批量写入」的覆盖语义。
 */
@Service
public class RoleAuthServiceImpl implements RoleAuthService {

    /** 授权类型：1 菜单 */
    private static final boolean TYPE_MENU = true;

    @Autowired
    private AdRoleAuthMapper adRoleAuthMapper;

    @Override
    public ResponseResult list(String roleId) {
        Integer id = parseId(roleId);
        if (id == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "角色ID无效");
        }
        return ResponseResult.okResult(adRoleAuthMapper.selectEntryIds(id, TYPE_MENU));
    }

    @Override
    public ResponseResult save(String roleId, List<String> entryIds) {
        Integer id = parseId(roleId);
        if (id == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "角色ID无效");
        }
        List<Integer> ids = new ArrayList<>();
        if (entryIds != null) {
            for (String entryId : entryIds) {
                Integer parsed = parseId(entryId);
                if (parsed != null) {
                    ids.add(parsed);
                }
            }
        }
        adRoleAuthMapper.deleteByRoleIdAndType(id, TYPE_MENU);
        if (!ids.isEmpty()) {
            // ad_role_auth 无自增列：id 取 max(id)+1 递增
            Integer maxId = adRoleAuthMapper.selectMaxId();
            int base = maxId == null ? 0 : maxId;
            Date now = new Date();
            List<AdRoleAuth> records = new ArrayList<>();
            for (int i = 0; i < ids.size(); i++) {
                AdRoleAuth record = new AdRoleAuth();
                record.setId(base + i + 1);
                record.setRoleId(id);
                record.setType(TYPE_MENU);
                record.setEntryId(ids.get(i));
                record.setCreatedTime(now);
                records.add(record);
            }
            adRoleAuthMapper.batchInsert(records);
        }
        return ResponseResult.okResult(AppHttpCodeEnum.SUCCESS);
    }

    /** 优先按 IdEncrypt 解密，失败回退明文数字；无法解析返回 null */
    private Integer parseId(String value) {
        if (StringUtils.isEmpty(value)) {
            return null;
        }
        try {
            return IdsUtils.decryptInt(value.trim());
        } catch (Exception e) {
            try {
                return Integer.valueOf(value.trim());
            } catch (NumberFormatException ex) {
                return null;
            }
        }
    }
}
