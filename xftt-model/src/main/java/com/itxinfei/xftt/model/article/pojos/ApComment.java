package com.itxinfei.xftt.model.article.pojos;

import com.itxinfei.xftt.model.annotation.IdEncrypt;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class ApComment {

    /** 评论 ID：入参/出参均为加密串（APP-F13） */
    @IdEncrypt
    private Integer id;
    private Integer authorId;
    private String authorName;
    /** 文章 ID：入参加密串按契约解密，输出同样加密 */
    @IdEncrypt
    private Integer entryId;
    private Integer channelId;
    private Boolean type;
    private String content;
    private String image;
    private Integer likes;
    private Integer reply;
    private Byte flag;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String address;
    private Integer ord;
    private Date createdTime;
    private Date updatedTime;

}