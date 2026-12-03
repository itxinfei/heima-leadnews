package com.itxinfei.xftt.media.service;

import com.itxinfei.xftt.model.common.dtos.ResponseResult;

public interface UserFanService {

    /**
     * 当前登录作者的粉丝分页列表（WM-F10）
     */
    ResponseResult fans(Integer page, Integer size);
}
