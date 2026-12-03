package com.itxinfei.xftt.model.article.pojos;

import com.itxinfei.xftt.model.annotation.IdEncrypt;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class ApCommentRepay {
    private Integer id;
    private Integer authorId;
    private String authorName;
    /** 所属评论 ID（入参为加密串，按全局契约解密） */
    @IdEncrypt
    private Integer commentId;
    private String content;
    private Integer likes;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String address;
    private Date createdTime;
    private Date updatedTime;

}