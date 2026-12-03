package com.itxinfei.xftt.login.controller.inner;

import com.itxinfei.xftt.login.service.AppUserMessageService;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.user.dtos.MessageSaveDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 服务间内部接口：保存用户消息并推送。
 * 统一前缀 /inner/**，由 AppTokenFilter / AppCheckSignFilter 放行（不校验端侧 token）。
 */
@RestController
@RequestMapping("/inner/message")
public class InnerMessageController {

    @Autowired
    private AppUserMessageService messageService;

    @PostMapping("/save")
    public ResponseResult save(@RequestBody MessageSaveDto dto) {
        if (dto == null || dto.getUserId() == null || dto.getType() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_REQUIRE, "userId 与 type 不能为空");
        }
        messageService.saveMessage(dto.getUserId(), dto.getSenderId(), dto.getType(), dto.getContent());
        return ResponseResult.okResult(null);
    }
}
