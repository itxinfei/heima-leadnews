package com.itxinfei.xftt.article.controller.v1;

import com.itxinfei.xftt.model.admin.pojos.AdChannel;
import com.itxinfei.xftt.model.article.dtos.ChannelSaveDto;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.mappers.admin.AdChannelMapper;
import com.itxinfei.xftt.model.mappers.app.ApUserChannelMapper;
import com.itxinfei.xftt.model.user.pojos.ApUser;
import com.itxinfei.xftt.model.user.pojos.ApUserChannel;
import com.itxinfei.xftt.utils.threadlocal.AppThreadLocalUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * APP 端频道接口：供首页频道栏动态加载，以及 APP-F21 用户频道偏好（排序/增删）持久化。
 */
@RestController
@RequestMapping("/api/v1/channel")
public class ChannelController {

    @Autowired
    private AdChannelMapper adChannelMapper;

    @Autowired
    private ApUserChannelMapper apUserChannelMapper;

    /**
     * 全部启用频道（管理页「新增」候选集）
     */
    @GetMapping("/list")
    public ResponseResult list() {
        List<AdChannel> channels = adChannelMapper.selectAll();
        List<Map<String, Object>> options = channels.stream()
                .filter(channel -> channel.getStatus() == null || channel.getStatus())
                .sorted((a, b) -> Integer.compare(a.getOrd() == null ? 0 : a.getOrd(), b.getOrd() == null ? 0 : b.getOrd()))
                .map(channel -> {
                    Map<String, Object> option = new HashMap<>();
                    option.put("id", channel.getId());
                    option.put("name", channel.getName());
                    return option;
                })
                .collect(Collectors.toList());
        return ResponseResult.okResult(options);
    }

    /**
     * 当前登录用户的频道偏好（APP-F21）；未登录返回需要登录
     */
    @GetMapping("/user/list")
    public ResponseResult userList() {
        ApUser user = currentUser();
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.TOKEN_REQUIRE, "请先登录");
        }
        return ResponseResult.okResult(apUserChannelMapper.selectByUserId(user.getId().intValue()));
    }

    /**
     * 全量覆盖保存当前用户的频道偏好（APP-F21）
     */
    @PostMapping("/user/save")
    public ResponseResult userSave(@RequestBody List<ChannelSaveDto> body) {
        ApUser user = currentUser();
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.TOKEN_REQUIRE, "请先登录");
        }
        List<ChannelSaveDto> saves = body == null ? new ArrayList<>() : body;
        Integer userId = user.getId().intValue();
        apUserChannelMapper.deleteByUserId(userId);
        List<ApUserChannel> records = new ArrayList<>();
        for (ChannelSaveDto dto : saves) {
            if (dto == null || dto.getChannelId() == null || StringUtils.isBlank(dto.getName())) {
                continue;
            }
            ApUserChannel record = new ApUserChannel();
            record.setChannelId(dto.getChannelId());
            record.setUserId(userId);
            record.setName(dto.getName().trim());
            record.setOrd(dto.getOrd() == null ? (short) (records.size() + 1) : dto.getOrd().shortValue());
            record.setCreatedTime(new Date());
            records.add(record);
        }
        if (!records.isEmpty()) {
            // ap_user_channel 无自增列：id 取 max(id)+1 递增
            Integer maxId = apUserChannelMapper.selectMaxId();
            int base = maxId == null ? 0 : maxId;
            for (int i = 0; i < records.size(); i++) {
                records.get(i).setId(base + i + 1);
            }
            apUserChannelMapper.batchInsert(records);
        }
        return ResponseResult.okResult(AppHttpCodeEnum.SUCCESS);
    }

    /** 取当前登录用户，未登录或上下文缺失返回 null */
    private ApUser currentUser() {
        ApUser user = AppThreadLocalUtils.getUser();
        if (user == null || user.getId() == null) {
            return null;
        }
        return user;
    }
}
