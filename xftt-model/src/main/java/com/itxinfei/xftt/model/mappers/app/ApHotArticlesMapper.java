package com.itxinfei.xftt.model.mappers.app;

import com.itxinfei.xftt.model.article.dtos.ArticleHomeDto;
import com.itxinfei.xftt.model.article.pojos.ApHotArticles;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ApHotArticlesMapper {

    /**
     * 插入热文章数据
     *
     * @param record
     * @return
     */
    int insert(ApHotArticles record);

    /**
     * 删除指定时间（含）之后创建的热文章，用于每次重算前清理当天旧数据，避免无限累积
     *
     * @param createdTime 时间下限（通常传当天 00:00:00）
     * @return
     */
    int deleteByCreatedTimeGreaterEqual(@Param("createdTime") String createdTime);

    /**
     * 移除传入日期之前的文章
     *
     * @param removeDate
     * @return
     */
    int removeHotArticle(String removeDate);

    /**
     * 根据ID删除
     *
     * @param id
     */
    void deleteById(Integer id);

    /**
     * 查询热文章ID
     *
     * @param entryId
     * @param dto
     * @return
     */
    List<ApHotArticles> loadArticleIdListByEntryId(@Param("entryId") Integer entryId, @Param("dto") ArticleHomeDto dto, @Param("type") short type);


    List<ApHotArticles> selectList(ApHotArticles apHotArticles);


    List<ApHotArticles> selectExpireMonth();

    /**
     * 查询今天最大ID
     * @param today
     * @return
     */
    Integer selectTodayMaxScore(String today);

    /**
     * 文章已经阅读
     * @param entryId
     * @param articleId
     * @return
     */
    int updateReadStatus(@Param("entryId") Integer entryId,@Param("articleId") Integer articleId);

    List<ApHotArticles> loadHotListByLocation(@Param("dto") ArticleHomeDto dto,@Param("type") short type);
}