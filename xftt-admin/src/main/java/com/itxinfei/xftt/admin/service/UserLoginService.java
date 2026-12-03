package com.itxinfei.xftt.admin.service;

import com.itxinfei.xftt.model.admin.pojos.AdUser;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;

public interface UserLoginService {

    /**
     * 登录
     *
     * @param user
     * @return
     */
    ResponseResult login(AdUser user);


}
