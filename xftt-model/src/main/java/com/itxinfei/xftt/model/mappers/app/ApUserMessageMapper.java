package com.itxinfei.xftt.model.mappers.app;

import com.itxinfei.xftt.model.user.pojos.ApUserMessage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ApUserMessageMapper {

    int insertSelective(ApUserMessage record);

    /** 当前用户的消息分页（按创建时间倒序） */
    List<ApUserMessage> selectPageByUserId(@Param("userId") Long userId,
                                           @Param("offset") Integer offset,
                                           @Param("size") Integer size);

    /** 当前用户的消息总数 */
    int countByUserId(@Param("userId") Long userId);

    /** 当前用户的未读数（is_read 为 0 或 NULL 均视为未读） */
    int countUnreadByUserId(@Param("userId") Long userId);

    /** 全部标记已读，返回受影响行数 */
    int readAllByUserId(@Param("userId") Long userId);
}
