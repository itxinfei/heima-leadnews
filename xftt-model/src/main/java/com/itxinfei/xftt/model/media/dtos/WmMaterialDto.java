package com.itxinfei.xftt.model.media.dtos;

import com.itxinfei.xftt.model.annotation.IdEncrypt;
import lombok.Data;

@Data
public class WmMaterialDto {

    @IdEncrypt
    private Integer id;

//    private String url;
}
