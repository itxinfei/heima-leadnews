package com.xftt.media.apis;

import com.xftt.model.admin.pojos.AdChannel;
import com.xftt.model.common.dtos.ResponseResult;

public interface AdChannelControllerApi {

    public ResponseResult selectAll();

    /**
     * 新增/编辑频道（WM-F08）
     */
    public ResponseResult saveChannel(AdChannel channel);

    /**
     * 删除频道（WM-F08）
     */
    public ResponseResult delChannel(AdChannel channel);
}
