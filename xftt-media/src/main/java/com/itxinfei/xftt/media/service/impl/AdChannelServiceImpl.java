package com.itxinfei.xftt.media.service.impl;

import com.itxinfei.xftt.media.service.AdChannelService;
import com.itxinfei.xftt.model.admin.pojos.AdChannel;
import com.itxinfei.xftt.model.mappers.admin.AdChannelMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class AdChannelServiceImpl implements AdChannelService {

    @Autowired
    private AdChannelMapper adChannelMapper;

    @Override
    public List<AdChannel> selectAll() {
        return adChannelMapper.selectAll();
    }

    @Override
    public AdChannel saveChannel(AdChannel channel) {
        if (channel == null || StringUtils.isEmpty(channel.getName())) {
            return null;
        }
        // 名称查重（排除自身）
        AdChannel exist = adChannelMapper.selectByName(channel.getName());
        if (exist != null && !exist.getId().equals(channel.getId())) {
            return null;
        }
        if (channel.getId() == null) {
            // ad_channel 无自增列，程序生成 id
            Integer maxId = adChannelMapper.selectMaxId();
            channel.setId(maxId == null ? 1 : maxId + 1);
            channel.setCreatedTime(new Date());
            adChannelMapper.insertSelective(channel);
            return channel;
        }
        AdChannel current = adChannelMapper.selectByPrimaryKey(channel.getId());
        if (current == null) {
            return null;
        }
        adChannelMapper.updateByPrimaryKeySelective(channel);
        return adChannelMapper.selectByPrimaryKey(channel.getId());
    }

    @Override
    public boolean delChannel(Integer id) {
        if (id == null || adChannelMapper.selectByPrimaryKey(id) == null) {
            return false;
        }
        // 被文章引用的频道不允许删除
        if (adChannelMapper.countArticleRef(id) > 0) {
            return false;
        }
        adChannelMapper.deleteById(id);
        return true;
    }
}
