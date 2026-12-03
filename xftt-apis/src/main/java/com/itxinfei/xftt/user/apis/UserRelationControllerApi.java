package com.itxinfei.xftt.user.apis;

import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.user.dtos.UserRelationDto;

public interface UserRelationControllerApi {

    /**
     * 关注或取消关注
     */
    ResponseResult follow(UserRelationDto dto);
}
