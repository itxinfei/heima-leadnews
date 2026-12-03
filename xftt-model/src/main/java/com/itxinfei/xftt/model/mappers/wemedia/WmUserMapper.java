package com.itxinfei.xftt.model.mappers.wemedia;

import com.itxinfei.xftt.model.media.pojos.WmUser;

public interface WmUserMapper {
    WmUser selectByName(String name);

    WmUser selectById(Long id);
}