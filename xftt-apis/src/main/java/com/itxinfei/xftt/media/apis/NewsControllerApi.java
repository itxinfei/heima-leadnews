package com.itxinfei.xftt.media.apis;

import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.media.dtos.WmNewsDto;
import com.itxinfei.xftt.model.media.dtos.WmNewsPageReqDto;

public interface NewsControllerApi {

    /**
     * 保存文章
     * @param dto
     * @return
     */
    public ResponseResult submitNews(WmNewsDto dto);

    /**
     * 保存草稿
     * @return
     */
    public ResponseResult saveDraftNews(WmNewsDto dto);

    /**
     * 用户查询文章列表
     * @param dto
     * @return
     */
    public ResponseResult listByUser(WmNewsPageReqDto dto);

    /**
     * 根据id获取文章信息
     * @param dto
     * @return
     */
    public ResponseResult wmNews(WmNewsDto dto);

    /**
     * 删除文章
     * @param dto
     * @return
     */
    public ResponseResult delNews(WmNewsDto dto);

    /**
     * 文章上架/下架（WM-F07）
     * 仅允许「审核通过(8)」与「已发布(9)」之间切换：
     * status=8 -> 上架为 9；status=9 -> 下架为 8。
     *
     * @param dto id + 目标状态
     * @return
     */
    public ResponseResult downOrUp(WmNewsDto dto);
}
