package com.itxinfei.xftt.behavior.service;

import com.itxinfei.xftt.model.behavior.dtos.UnLikesBehaviorDto;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;

public interface AppUnLikesBehaviorService {

    /**
     * 保存不喜欢数据
     * @param dto
     * @return
     */
    public ResponseResult saveUnLikesBehavior(UnLikesBehaviorDto dto);
}
