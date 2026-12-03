package com.itxinfei.xftt.model.mappers.app;

import com.itxinfei.xftt.model.user.pojos.ApUserChannel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * APP-F21：用户频道偏好（ap_user_channel）。
 * 用户可自定义首页频道的排序与可见集合，保存为全量覆盖语义。
 */
public interface ApUserChannelMapper {

    /**
     * 按用户查询频道偏好（按 ord 升序）
     */
    List<ApUserChannel> selectByUserId(@Param("userId") Integer userId);

    /**
     * 清空某用户的频道偏好
     */
    int deleteByUserId(@Param("userId") Integer userId);

    /**
     * 当前最大 id（ap_user_channel 无自增列，新增时程序生成 id）
     */
    Integer selectMaxId();

    /**
     * 批量写入频道偏好（调用方负责生成 id）
     */
    int batchInsert(@Param("records") List<ApUserChannel> records);
}
