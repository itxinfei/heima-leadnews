package com.itxinfei.xftt.behavior.service;

import com.itxinfei.xftt.model.behavior.dtos.ShowBehaviorDto;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;

public interface AppShowBehaviorService {
    ResponseResult saveShowBehavior(ShowBehaviorDto dto);
}
