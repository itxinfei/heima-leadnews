package com.itxinfei.xftt.model.mappers.admin;

import com.itxinfei.xftt.model.admin.pojos.AdChannel;

import java.util.List;

public interface AdChannelMapper {
    /**
     * 查询所有
     */
    public List<AdChannel> selectAll();

    AdChannel selectByPrimaryKey(Integer id);

    /**
     * 按名称查询（新增查重）
     */
    AdChannel selectByName(String name);

    /**
     * 当前最大 id（ad_channel 无自增列，新增时程序生成 id）
     */
    Integer selectMaxId();

    int insertSelective(AdChannel record);

    int updateByPrimaryKeySelective(AdChannel record);

    int deleteById(Integer id);

    /**
     * 统计引用该频道的文章数（删除前校验）
     */
    int countArticleRef(Integer id);
}