package com.itxinfei.xftt.login.apis;

import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.user.pojos.ApUser;

public interface LoginControllerApi {

    ResponseResult login(ApUser user);
}
