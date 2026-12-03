package com.itxinfei.xftt.media.controller.v1;

import com.itxinfei.xftt.media.service.UserFanService;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/media")
public class UserFanController {

    @Autowired
    UserFanService userFanService;

    /**
     * 当前登录作者的粉丝分页列表（WM-F10）
     */
    @GetMapping("/fans")
    public ResponseResult fans(@RequestParam(value = "page", defaultValue = "1") Integer page,
                               @RequestParam(value = "size", defaultValue = "10") Integer size) {
        return userFanService.fans(page, size);
    }
}
