package com.itxinfei.xftt.behavior.service;

import com.itxinfei.xftt.model.behavior.dtos.LikesBehaviorDto;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;

public interface AppLikesBehaviorService {

    public ResponseResult saveLikesBehavior(LikesBehaviorDto dto);
}
