package com.itxinfei.xftt.admin.controller.v1;

import com.itxinfei.xftt.admin.service.RoleAuthService;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 角色菜单授权（AD-F10）。
 * id 入参支持 IdEncrypt 密文或明文数字；鉴权沿用 /api/v1/admin 既有 AdminTokenFilter。
 */
@RestController
@RequestMapping("/api/v1/admin/role/auth")
public class RoleAuthController {

    @Autowired
    private RoleAuthService roleAuthService;

    /** 查询角色已授权的菜单 id 列表 */
    @GetMapping("/list")
    public ResponseResult list(@RequestParam("role_id") String roleId) {
        return roleAuthService.list(roleId);
    }

    /** 覆盖式保存角色菜单授权 */
    @PostMapping("/save")
    public ResponseResult save(@RequestBody RoleAuthSaveRequest request) {
        if (request == null) {
            return ResponseResult.errorResult(com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum.PARAM_INVALID);
        }
        return roleAuthService.save(request.getRoleId(), request.getEntryIds());
    }

    /** 保存入参：entryIds 允许密文串或明文数字 */
    public static class RoleAuthSaveRequest {
        private String roleId;
        private List<String> entryIds;

        public String getRoleId() {
            return roleId;
        }

        public void setRoleId(String roleId) {
            this.roleId = roleId;
        }

        public List<String> getEntryIds() {
            return entryIds;
        }

        public void setEntryIds(List<String> entryIds) {
            this.entryIds = entryIds;
        }
    }
}
