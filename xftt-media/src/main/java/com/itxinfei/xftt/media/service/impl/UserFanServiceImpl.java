package com.itxinfei.xftt.media.service.impl;

import com.itxinfei.xftt.media.service.UserFanService;
import com.itxinfei.xftt.model.common.dtos.PageResponseResult;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.mappers.app.ApUserFanMapper;
import com.itxinfei.xftt.model.mappers.app.ApUserFollowMapper;
import com.itxinfei.xftt.model.mappers.wemedia.WmUserMapper;
import com.itxinfei.xftt.model.media.dtos.ApUserFanDto;
import com.itxinfei.xftt.model.media.pojos.WmUser;
import com.itxinfei.xftt.model.user.pojos.ApUserFan;
import com.itxinfei.xftt.model.user.pojos.ApUserFollow;
import com.itxinfei.xftt.utils.common.BurstUtils;
import com.itxinfei.xftt.utils.threadlocal.WmThreadLocalUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserFanServiceImpl implements UserFanService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;

    @Autowired
    WmUserMapper wmUserMapper;

    @Autowired
    ApUserFanMapper apUserFanMapper;

    @Autowired
    ApUserFollowMapper apUserFollowMapper;

    @Override
    public ResponseResult fans(Integer page, Integer size) {
        WmUser user = WmThreadLocalUtils.getUser();
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        int[] ps = normalize(page, size);
        WmUser wmUser = wmUserMapper.selectById(user.getId());
        // admin 等未绑定 APP 账号的作者没有粉丝概念，返回空分页
        if (wmUser == null || wmUser.getApUserId() == null) {
            PageResponseResult empty = new PageResponseResult(ps[0], ps[1], 0);
            empty.setData(Collections.emptyList());
            return empty;
        }
        String burst = BurstUtils.groudOne(wmUser.getApUserId());
        Long authorId = wmUser.getApUserId();
        List<ApUserFan> rows = apUserFanMapper.selectFansByUserId(burst, authorId.intValue(),
                (ps[0] - 1) * ps[1], ps[1]);
        int total = apUserFanMapper.countFansByUserId(burst, authorId.intValue());

        Set<Long> followedIds = loadFollowedIds(burst, authorId, rows);

        List<ApUserFanDto> data = new ArrayList<>(rows.size());
        for (ApUserFan row : rows) {
            ApUserFanDto dto = new ApUserFanDto();
            BeanUtils.copyProperties(row, dto);
            dto.setIsFollow(row.getFansId() != null && followedIds.contains(row.getFansId()));
            data.add(dto);
        }
        PageResponseResult result = new PageResponseResult(ps[0], ps[1], total);
        result.setData(data);
        return result;
    }

    /**
     * 批量查当前作者已关注的粉丝 id 集合，用于填充 isFollow（互相关注）
     */
    private Set<Long> loadFollowedIds(String burst, Long authorId, List<ApUserFan> rows) {
        if (rows.isEmpty()) {
            return Collections.emptySet();
        }
        List<Integer> followIds = rows.stream()
                .map(ApUserFan::getFansId)
                .filter(Objects::nonNull)
                .map(Long::intValue)
                .distinct()
                .collect(Collectors.toList());
        List<ApUserFollow> follows = apUserFollowMapper.selectByUserIdAndFollowIds(burst, authorId, followIds);
        return follows.stream()
                .map(ApUserFollow::getFollowId)
                .filter(Objects::nonNull)
                .map(Integer::longValue)
                .collect(Collectors.toSet());
    }

    /**
     * 分页参数规范化：默认第 1 页、每页 10 条，单页上限 100（与 APP 端口径一致）
     */
    private int[] normalize(Integer page, Integer size) {
        int p = (page == null || page < 1) ? DEFAULT_PAGE : page;
        int s = (size == null || size < 1) ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        return new int[]{p, s};
    }
}
