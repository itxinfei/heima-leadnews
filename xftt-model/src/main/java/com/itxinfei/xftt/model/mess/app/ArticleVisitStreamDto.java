package com.itxinfei.xftt.model.mess.app;

import lombok.Data;

@Data
public class ArticleVisitStreamDto {
    private Integer articleId;
    private long view;
    private long collect;
    private long commont;
    private long like;
}
