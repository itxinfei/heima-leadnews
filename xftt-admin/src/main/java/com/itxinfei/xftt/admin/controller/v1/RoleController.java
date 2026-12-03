package com.itxinfei.xftt.admin.controller.v1;

import com.itxinfei.xftt.admin.service.RoleService;
import com.itxinfei.xftt.model.admin.pojos.AdRole;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 角色管理（AD-F10）。菜单授权见 RoleAuthController。鉴权沿用既有 AdminTokenFilter。
 */
@RestController
@RequestMapping("/api/v1/admin/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    /** 全部角色 */
    @GetMapping("/list")
    public ResponseResult list() {
        return roleService.list();
    }

    /** 新增/修改：id 为空走新增 */
    @PostMapping("/save")
    public ResponseResult save(@RequestBody AdRole role) {
        return roleService.save(role);
    }

    /** 删除（同步清理授权与用户绑定） */
    @PostMapping("/delete")
    public ResponseResult delete(@RequestBody IdRequest request) {
        return roleService.delete(request == null ? null : request.getId());
    }

    /** id 入参 */
    public static class IdRequest {
        private Integer id;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }
    }
}
