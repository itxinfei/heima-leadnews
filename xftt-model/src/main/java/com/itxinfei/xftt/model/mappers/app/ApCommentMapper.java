package com.itxinfei.xftt.model.mappers.app;

import com.itxinfei.xftt.model.article.pojos.ApComment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ApCommentMapper {

    /**
     * 按文章查询评论（含作者昵称）
     */
    List<ApComment> selectByEntryId(@Param("entryId") Integer entryId);

    /**
     * 按主键查询评论（用于回复时定位被回复人）
     */
    ApComment selectById(@Param("id") Integer id);

    /**
     * 新增评论
     */
    void insert(ApComment apComment);

    /**
     * 评论点赞数 +1
     */
    int addLike(@Param("id") Integer id);

    /**
     * 回复数刷新（APP-F13）
     */
    int updateReplyCount(@Param("commentId") Integer commentId);
}
