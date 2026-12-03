package com.itxinfei.xftt.model.mappers.app;

import com.itxinfei.xftt.model.behavior.pojos.ApUnlikesBehavior;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ApUnlikesBehaviorMapper {
    /**
     * 选择最后一条不喜欢数据
     * @return
     */
    ApUnlikesBehavior selectLastUnLike(@Param("entryId") Integer entryId,@Param("articleId")  Integer articleId);

    int insert(ApUnlikesBehavior record);

    /**
     * APP-F14：查询某行为实体下“最近一次仍为不喜欢(type=0)”的文章 ID 列表，用于推荐流过滤。
     */
    List<Integer> selectDislikeArticleIds(@Param("entryId") Integer entryId);
}