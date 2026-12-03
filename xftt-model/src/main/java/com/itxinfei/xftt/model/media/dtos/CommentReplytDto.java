package com.itxinfei.xftt.model.media.dtos;

import com.itxinfei.xftt.model.annotation.IdEncrypt;
import lombok.Data;

@Data
public class CommentReplytDto {

    @IdEncrypt
    private Integer commentId;
    private String content;

}
