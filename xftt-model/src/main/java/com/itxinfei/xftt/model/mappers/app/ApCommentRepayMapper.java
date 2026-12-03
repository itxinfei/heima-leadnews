package com.itxinfei.xftt.model.mappers.app;

import com.itxinfei.xftt.model.article.pojos.ApCommentRepay;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ApCommentRepayMapper {

    /** 发表回复（APP-F13） */
    int insert(ApCommentRepay reply);

    /** 查询某条评论的回复列表 */
    List<ApCommentRepay> selectByCommentId(@Param("commentId") Integer commentId);

    /** 统计某条评论的回复数 */
    int countByCommentId(@Param("commentId") Integer commentId);
}
