package com.itxinfei.xftt.model.mappers.app;

import com.itxinfei.xftt.model.article.dtos.ArticleHomeDto;
import com.itxinfei.xftt.model.article.pojos.ApArticle;
import com.itxinfei.xftt.model.user.pojos.ApUserArticleList;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ApArticleMapper {
    List<ApArticle> loadArticleListByLocation(@Param("dto") ArticleHomeDto dto, @Param("type") Short type);

    List<ApArticle> loadArticleListByIdList(List<ApUserArticleList> list);

    ApArticle selectById(Long id);

    void insert(ApArticle apArticle);

    List<ApArticle> loadLastArticleForHot(String lastDay);

    /**
     * 更新文章数
     * @param articleId
     * @param viewCount
     * @param collectCount
     * @param commontCount
     * @param likeCount
     * @return
     */
    int updateArticleView(@Param("articleId") Integer articleId, @Param("viewCount") long viewCount,@Param("collectCount") long collectCount,@Param("commontCount") long commontCount,@Param("likeCount") long likeCount);

    /**
     * 依据文章IDS来获取文章详细内容
     * @param list 文章ID
     * @return
     */
    List<ApArticle> loadArticleListByIdListV2(List<Integer> list);

    /**
     * 查询
     *
     * @param apArticle
     * @return
     */
    List<ApArticle> selectList(ApArticle apArticle);

        /** ES 回填批量拉取（BE-F04）：按 id 递增翻批 */
    List<ApArticle> selectBackfillBatch(@Param("lastId") Long lastId, @Param("limit") int limit);

    /**
     * APP-F19 相关推荐：同频道、排除当前文章、仅未删除，按发布时间倒序
     *
     * @param channelId  频道 ID
     * @param excludeId  需排除的文章 ID（当前详情文章）
     * @param limit      条数
     */
    List<ApArticle> selectRelated(@Param("channelId") Integer channelId,
                                  @Param("excludeId") Integer excludeId,
                                  @Param("limit") int limit);
    /**
     * 更新
     * @param apArticle
     */
    void updateSyncStatus(ApArticle apArticle);


}
