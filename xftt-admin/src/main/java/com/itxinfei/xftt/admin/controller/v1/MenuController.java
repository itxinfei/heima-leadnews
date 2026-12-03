package com.itxinfei.xftt.admin.controller.v1;

import com.itxinfei.xftt.admin.service.MenuService;
import com.itxinfei.xftt.model.admin.pojos.AdMenu;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 菜单管理（AD-F10）。鉴权沿用 /api/v1/admin 既有 AdminTokenFilter。
 */
@RestController
@RequestMapping("/api/v1/admin/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    /** 全部菜单（平铺） */
    @GetMapping("/list")
    public ResponseResult list() {
        return menuService.list();
    }

    /** 新增/修改：id 为空走新增 */
    @PostMapping("/save")
    public ResponseResult save(@RequestBody AdMenu menu) {
        return menuService.save(menu);
    }

    /** 删除 */
    @PostMapping("/delete")
    public ResponseResult delete(@RequestBody IdRequest request) {
        return menuService.delete(request == null ? null : request.getId());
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
