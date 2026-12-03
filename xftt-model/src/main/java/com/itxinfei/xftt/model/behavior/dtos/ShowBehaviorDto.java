package com.itxinfei.xftt.model.behavior.dtos;


import com.itxinfei.xftt.model.annotation.IdEncrypt;
import com.itxinfei.xftt.model.article.pojos.ApArticle;
import lombok.Data;

import java.util.List;

@Data
public class ShowBehaviorDto {

    // 设备ID
    @IdEncrypt
    Integer equipmentId;
    List<ApArticle> articleIds;

}
