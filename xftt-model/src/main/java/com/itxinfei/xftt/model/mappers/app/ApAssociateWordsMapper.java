package com.itxinfei.xftt.model.mappers.app;

import com.itxinfei.xftt.model.article.pojos.ApAssociateWords;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ApAssociateWordsMapper {

    /**
     * 根据关键词查询联想词
     *
     * @param searchWords
     * @return
     */
    List<ApAssociateWords> selectByAssociateWords(@Param("searchWords") String searchWords, @Param("limit") int limit);

    /**
     * 查询联想词
     * @return
     */
    List<ApAssociateWords> selectAllAssociateWords();

}