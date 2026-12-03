package com.itxinfei.xftt.media.service;

import com.itxinfei.xftt.model.admin.pojos.AdChannel;

import java.util.List;

public interface AdChannelService {

    /**
     * 查询所有的频道
     * @return
     */
    List<AdChannel>  selectAll();

    /**
     * 新增/编辑频道（WM-F08）
     * id 为空则新增（程序生成 id），否则按 id 更新
     * @param channel
     * @return
     */
    AdChannel saveChannel(AdChannel channel);

    /**
     * 删除频道（WM-F08）：被文章引用时拒绝
     * @param id
     * @return 删除成功返回 true
     */
    boolean delChannel(Integer id);
}
