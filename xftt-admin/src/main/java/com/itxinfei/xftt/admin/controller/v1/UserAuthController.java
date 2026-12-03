package com.itxinfei.xftt.admin.controller.v1;

import com.itxinfei.xftt.admin.service.UserAuthService;
import com.itxinfei.xftt.model.admin.dtos.AuthReviewDto;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 实名认证审核（AD-F09）。
 * 鉴权沿用 /api/v1/admin 既有 AdminTokenFilter。
 */
@RestController
@RequestMapping("/api/v1/admin/user/auth")
public class UserAuthController {

    @Autowired
    private UserAuthService userAuthService;

    /** 认证列表（status 不传查全部；0/1/2/3） */
    @PostMapping("/list")
    public ResponseResult list(@RequestBody(required = false) AuthListRequest request) {
        if (request == null) {
            return userAuthService.list(null, 1, 10);
        }
        return userAuthService.list(request.getStatus(), request.getPage(), request.getSize());
    }

    /** 审核通过/驳回 */
    @PostMapping("/review")
    public ResponseResult review(@RequestBody AuthReviewDto dto) {
        return userAuthService.review(dto);
    }

    /** 列表入参（query 风格字段，与前端对齐） */
    public static class AuthListRequest {
        private Integer status;
        private Integer page;
        private Integer size;

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public Integer getPage() {
            return page;
        }

        public void setPage(Integer page) {
            this.page = page;
        }

        public Integer getSize() {
            return size;
        }

        public void setSize(Integer size) {
            this.size = size;
        }
    }
}
