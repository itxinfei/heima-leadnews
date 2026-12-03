package com.itxinfei.xftt.login.controller.v1;

import com.itxinfei.xftt.login.service.AppUserMessageService;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * APP 用户消息中心（APP-F15）。
 */
@RestController
@RequestMapping("/api/v1/user/message")
public class UserMessageController {

    @Autowired
    private AppUserMessageService messageService;

    /** 消息分页：query page,size（默认 1/10，单页上限 100） */
    @GetMapping("/list")
    public ResponseResult list(@RequestParam(value = "page", defaultValue = "1") Integer page,
                               @RequestParam(value = "size", defaultValue = "10") Integer size) {
        return messageService.list(page, size);
    }

    /** 未读数 */
    @GetMapping("/unread_count")
    public ResponseResult unreadCount() {
        return messageService.unreadCount();
    }

    /** 全部标记已读 */
    @PostMapping("/read_all")
    public ResponseResult readAll() {
        return messageService.readAll();
    }
}
