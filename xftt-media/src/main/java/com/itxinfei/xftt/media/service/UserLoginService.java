package com.itxinfei.xftt.media.service;

import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.media.pojos.WmUser;

public interface UserLoginService {

    /**
     * 登录方法
     */
    public ResponseResult login(WmUser user);
}
