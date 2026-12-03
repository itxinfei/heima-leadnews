package com.itxinfei.xftt.article.controller.v1;

import com.itxinfei.xftt.article.apis.ArticleHomeControllerApi;
import com.itxinfei.xftt.article.service.AppArticleService;
import com.itxinfei.xftt.common.article.constans.ArticleConstans;
import com.itxinfei.xftt.model.article.dtos.ArticleHomeDto;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * 文章列表
 *
 */
@RestController
@RequestMapping("/api/v1/article")
public class ArticleHomeController implements ArticleHomeControllerApi {

    @Autowired
    private AppArticleService appArticleService;

    // 入参统一走 JSON body（与 v2 同口径）：频道筛选 tag 才能绑定，否则 JSON body 会被忽略导致筛选失效
    @Override
    @PostMapping("/load")
    public ResponseResult load(@RequestBody(required = false) ArticleHomeDto dto) {
        return appArticleService.load(dto, ArticleConstans.LOADTYPE_LOAD_MORE);
    }

    @Override
    @PostMapping("/loadmore")
    public ResponseResult loadMore(@RequestBody(required = false) ArticleHomeDto dto) {
        return appArticleService.load(dto,ArticleConstans.LOADTYPE_LOAD_MORE);
    }

    @Override
    @PostMapping("/loadnew")
    public ResponseResult loadNew(@RequestBody(required = false) ArticleHomeDto dto) {
        return appArticleService.load(dto,ArticleConstans.LOADTYPE_LOAD_NEW);
    }
}
