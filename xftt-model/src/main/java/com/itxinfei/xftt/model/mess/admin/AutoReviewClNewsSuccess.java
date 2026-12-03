package com.itxinfei.xftt.model.mess.admin;


import com.itxinfei.xftt.model.article.pojos.ApArticleConfig;
import com.itxinfei.xftt.model.article.pojos.ApArticleContent;
import com.itxinfei.xftt.model.article.pojos.ApAuthor;
import lombok.Data;

@Data
public class AutoReviewClNewsSuccess {
    private ApArticleConfig apArticleConfig;
    private ApArticleContent apArticleContent;
    private ApAuthor apAuthor;

}
