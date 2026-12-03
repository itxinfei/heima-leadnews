package com.itxinfei.xftt.article.controller.v1;

import com.itxinfei.xftt.article.apis.ArticleInfoControllerApi;
import com.itxinfei.xftt.article.service.AppArticleInfoService;
import com.itxinfei.xftt.model.article.dtos.ArticleInfoDto;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.utils.common.IdsUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/article")
public class ArticleInfoController implements ArticleInfoControllerApi {


    @Autowired
    private AppArticleInfoService appArticleInfoService;

    @Override
    @PostMapping("/load_article_info")
    public ResponseResult loadArticleInfo(@RequestBody ArticleInfoDto dto) {
        return appArticleInfoService.getArticleInfo(dto.getArticleId());
    }

    /**
     * 详情扁平聚合端点：前端 GET /api/v1/article/{id}，返回 ArticleDetail 形状（含作者行与相关推荐）
     * @param id 前端持有的加密ID（兼容明文数字）
     */
    @GetMapping("/{id}")
    public ResponseResult getArticleDetail(@PathVariable("id") String id) {
        return appArticleInfoService.getArticleDetail(decryptId(id));
    }

    /** 详情页 ID 入参为加密串：优先解密，失败按明文数字处理 */
    private Integer decryptId(String value) {
        try {
            return IdsUtils.decryptInt(value);
        } catch (Exception e) {
            try {
                return Integer.valueOf(value);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("非法的文章ID");
            }
        }
    }

    @Override
    @PostMapping("/load_article_behavior")
    public ResponseResult loadArticleBehavior(@RequestBody ArticleInfoDto dto) {
        return appArticleInfoService.loadArticleBehavior(dto);
    }
}
