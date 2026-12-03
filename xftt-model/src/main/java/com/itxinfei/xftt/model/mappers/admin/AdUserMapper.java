package com.itxinfei.xftt.model.mappers.admin;

import com.itxinfei.xftt.model.admin.pojos.AdUser;

public interface AdUserMapper {

    AdUser selectByName(String name);
}