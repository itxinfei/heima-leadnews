package com.itxinfei.xftt.admin.apis;

import com.itxinfei.xftt.model.admin.pojos.AdUser;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;

public interface LoginControllerApi {

    /**
     * 登录
     * @param user
     * @return
     */
    public ResponseResult login(AdUser user);
}
