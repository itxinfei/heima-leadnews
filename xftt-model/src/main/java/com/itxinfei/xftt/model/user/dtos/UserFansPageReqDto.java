package com.itxinfei.xftt.model.user.dtos;

import com.itxinfei.xftt.model.common.dtos.PageRequestDto;
import lombok.Data;

@Data
public class UserFansPageReqDto extends PageRequestDto {
    private String fansName;
    private Short level;
}
