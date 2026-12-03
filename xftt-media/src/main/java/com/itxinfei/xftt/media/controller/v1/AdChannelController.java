package com.itxinfei.xftt.media.controller.v1;

import com.itxinfei.xftt.media.apis.AdChannelControllerApi;
import com.itxinfei.xftt.media.service.AdChannelService;
import com.itxinfei.xftt.model.admin.pojos.AdChannel;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/channel")
public class AdChannelController implements AdChannelControllerApi {

    @Autowired
    private AdChannelService adChannelService;

    @Override
    @RequestMapping("/channels")
    public ResponseResult selectAll() {
        return ResponseResult.okResult(adChannelService.selectAll());
    }

    /**
     * 新增/编辑频道（WM-F08）
     */
    @Override
    @PostMapping("/save")
    public ResponseResult saveChannel(@RequestBody AdChannel channel) {
        AdChannel saved = adChannelService.saveChannel(channel);
        if (saved == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "频道名称为空或已存在");
        }
        return ResponseResult.okResult(saved);
    }

    /**
     * 删除频道（WM-F08）：被文章引用时拒绝
     */
    @Override
    @PostMapping("/del")
    public ResponseResult delChannel(@RequestBody AdChannel channel) {
        boolean ok = channel != null && adChannelService.delChannel(channel.getId());
        if (!ok) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "频道不存在或被文章引用");
        }
        return ResponseResult.okResult(AppHttpCodeEnum.SUCCESS);
    }
}
