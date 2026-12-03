package com.itxinfei.xftt.model.article.pojos;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.itxinfei.xftt.model.annotation.DateConvert;
import com.itxinfei.xftt.model.annotation.IdEncrypt;
import lombok.Data;

import java.util.Date;

/**
 * ES 索引文档是 ap_article + ap_article_content 的宽表，字段多于本 POJO，
 * 反序列化搜索命中结果时忽略多余字段。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApArticle {
    private Integer id;
    private String title;
    @IdEncrypt
    private Long authorId;
    private String authorName;
    @IdEncrypt
    private Integer channelId;
    private String channelName;
    private Short layout;
    private Byte flag;
    private String images;
    private String labels;
    private Integer likes;
    private Integer collection;
    private Integer comment;
    private Integer views;
    private Integer provinceId;
    private Integer cityId;
    private Integer countyId;
    @DateConvert("yyyyMMddHHmmss")
    private Date createdTime;
    @DateConvert("yyyyMMddHHmmss")
    private Date publishTime;
    private Boolean syncStatus;
    private Boolean origin;

}