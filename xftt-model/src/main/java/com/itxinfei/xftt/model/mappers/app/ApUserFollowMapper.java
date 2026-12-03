package com.itxinfei.xftt.model.mappers.app;

import com.itxinfei.xftt.model.user.pojos.ApUserFollow;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ApUserFollowMapper {
    ApUserFollow selectByFollowId(@Param("burst") String burst,@Param("userId") Long userId,@Param("followId") Integer followId);

    int insert(ApUserFollow record);;
    int deleteByFollowId(@Param("burst") String burst,@Param("userId")Long userId,@Param("followId")Integer followId);

    /** 关注列表分页（BE-F03） */
    List<ApUserFollow> selectFollowsByUserId(@Param("burst") String burst, @Param("userId") Long userId,
                                             @Param("offset") int offset, @Param("size") int size);

    int countByUserId(@Param("burst") String burst, @Param("userId") Long userId);

    /** 批量查询当前用户是否已关注指定的一批作者（WM-F10 粉丝列表 isFollow） */
    List<ApUserFollow> selectByUserIdAndFollowIds(@Param("burst") String burst, @Param("userId") Long userId,
                                                   @Param("followIds") List<Integer> followIds);
}