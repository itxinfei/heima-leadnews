package com.xftt.admin.service.impl;

import com.xftt.admin.service.UserAuthService;
import com.xftt.model.admin.dtos.AuthReviewDto;
import com.xftt.model.common.dtos.PageResponseResult;
import com.xftt.model.common.dtos.ResponseResult;
import com.xftt.model.common.enums.AppHttpCodeEnum;
import com.xftt.model.mappers.app.ApUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 实名认证审核（AD-F09）。
 * 认证状态：0 未认证 / 1 待审核 / 2 已通过 / 3 已驳回。
 */
@Service
public class UserAuthServiceImpl implements UserAuthService {

    private static final Logger log = LoggerFactory.getLogger(UserAuthServiceImpl.class);

    @Autowired
    private ApUserMapper apUserMapper;

    @Override
    public ResponseResult list(Integer status, Integer page, Integer size) {
        int p = page == null || page < 1 ? 1 : page;
        int s = size == null || size < 1 ? 10 : Math.min(size, 50);
        int total = apUserMapper.countAuth(status);
        PageResponseResult result = new PageResponseResult(p, s, total);
        result.setData(apUserMapper.selectAuthList(status, (p - 1) * s, s));
        return result;
    }

    @Override
    public ResponseResult review(AuthReviewDto dto) {
        if (dto == null || dto.getId() == null || dto.getStatus() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }
        if (dto.getStatus() != 2 && dto.getStatus() != 3) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "审核状态仅支持 2(通过)/3(驳回)");
        }
        if (apUserMapper.selectById(dto.getId()) == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "用户不存在");
        }
        apUserMapper.updateCertification(dto.getId(), dto.getStatus());
        // 驳回原因暂无独立存储列，先落日志便于追溯
        log.info("user auth reviewed, userId={}, status={}, msg={}", dto.getId(), dto.getStatus(), dto.getMsg());
        return ResponseResult.okResult(AppHttpCodeEnum.SUCCESS);
    }
}
