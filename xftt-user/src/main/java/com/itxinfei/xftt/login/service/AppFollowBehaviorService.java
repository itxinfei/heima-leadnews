package com.itxinfei.xftt.login.service;

import com.itxinfei.xftt.model.behavior.dtos.FollowBehaviorDto;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;

public interface AppFollowBehaviorService {
    /**
     * 存储关注行为数据
     */
    public ResponseResult saveFollowBehavior(FollowBehaviorDto dto);
}
