package com.itxinfei.xftt.article.apis;

import com.itxinfei.xftt.model.article.dtos.ArticleInfoDto;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;

public interface ArticleInfoControllerApi {

    public ResponseResult loadArticleInfo(ArticleInfoDto dto);

    ResponseResult loadArticleBehavior(ArticleInfoDto dto);
}
