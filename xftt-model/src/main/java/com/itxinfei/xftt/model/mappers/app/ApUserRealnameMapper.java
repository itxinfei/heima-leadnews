package com.itxinfei.xftt.model.mappers.app;

import com.itxinfei.xftt.model.user.pojos.ApUserRealname;
import org.apache.ibatis.annotations.Param;

/**
 * APP 实名认证信息表（APP-F12）
 */
public interface ApUserRealnameMapper {

    /** 按用户 ID 查询认证记录 */
    ApUserRealname selectByUserId(Integer userId);

    /** 当前最大主键（新增时 max+1，避免依赖 ZK 序列） */
    Integer selectMaxId();

    /** 新增认证记录 */
    int insert(ApUserRealname entity);

    /** 提交审核：更新姓名/证件号/状态/提交时间 */
    int updateForSubmit(ApUserRealname entity);

    /**
     * 审核回写（AD-F09 联动）：
     * status 取 ap_user_realname 口径（2 审核失败 / 9 审核通过），reason 为驳回原因。
     */
    int updateStatusByUserId(@Param("userId") Integer userId,
                             @Param("status") Integer status,
                             @Param("reason") String reason);
}
