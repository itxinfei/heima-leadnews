package com.itxinfei.xftt.media.apis;

import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.media.pojos.WmUser;

public interface LoginControllerApi {

    public ResponseResult login(WmUser user);
}
