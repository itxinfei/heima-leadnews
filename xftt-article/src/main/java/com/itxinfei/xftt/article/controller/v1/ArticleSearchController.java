package com.itxinfei.xftt.article.controller.v1;

import com.itxinfei.xftt.article.apis.ArticleSearchControllerApi;
import com.itxinfei.xftt.article.service.ApArticleSearchService;
import com.itxinfei.xftt.model.article.dtos.UserSearchDto;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/article/search")
public class ArticleSearchController implements ArticleSearchControllerApi {

    @Autowired
    private ApArticleSearchService apArticleSearchService;

    @Override
    @PostMapping("/load_search_history")
    public ResponseResult findUserSearch(@RequestBody UserSearchDto dto) {
        return apArticleSearchService.findUserSearch(dto);
    }

    @Override
    @PostMapping("/del_search")
    public ResponseResult delUserSearch(@RequestBody UserSearchDto dto) {
        return apArticleSearchService.delUserSearch(dto);
    }

    @Override
    @PostMapping("/clear_search")
    public ResponseResult clearUserSearch(@RequestBody UserSearchDto dto) {
        return apArticleSearchService.clearUserSearch(dto);
    }

    @Override
    @PostMapping("/load_hot_keywords")
    public ResponseResult hotkeywords(@RequestBody UserSearchDto dto) {
        return apArticleSearchService.hotkeywords(dto.getHotDate());
    }

    @Override
    @PostMapping("/associate_search")
    public ResponseResult searchassociate(@RequestBody UserSearchDto dto) {
        return apArticleSearchService.searchAssociate(dto);
    }

    @Override
    @PostMapping("/article_search")
    public ResponseResult esArticleSearch(@RequestBody UserSearchDto dto) {
        return apArticleSearchService.esArticleSearch(dto);
    }

    /** 存量文章回填 ES 索引（BE-F04）：lastId 为游标支持断点续跑，默认 0 表示全量；返回 {total,lastId,skipped} */
    @PostMapping("/index_backfill")
    public ResponseResult indexBackfill(@RequestParam(required = false, defaultValue = "0") Long lastId) {
        return apArticleSearchService.backfillIndex(lastId);
    }
}
