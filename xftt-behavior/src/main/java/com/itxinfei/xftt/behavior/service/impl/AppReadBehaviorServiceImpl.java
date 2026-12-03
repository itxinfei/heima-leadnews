package com.itxinfei.xftt.behavior.service.impl;

import com.itxinfei.xftt.behavior.kafka.BehaviorMessageSender;
import com.itxinfei.xftt.behavior.service.AppReadBehaviorService;
import com.itxinfei.xftt.behavior.service.BehaviorEntryService;
import com.itxinfei.xftt.common.kafka.messages.behavior.UserReadMessage;
import com.itxinfei.xftt.common.zookeeper.sequence.Sequences;
import com.itxinfei.xftt.model.behavior.dtos.ReadBehaviorDto;
import com.itxinfei.xftt.model.behavior.pojos.ApBehaviorEntry;
import com.itxinfei.xftt.model.behavior.pojos.ApReadBehavior;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.mappers.app.ApBehaviorEntryMapper;
import com.itxinfei.xftt.model.mappers.app.ApReadBehaviorMapper;
import com.itxinfei.xftt.model.user.pojos.ApUser;
import com.itxinfei.xftt.utils.common.BurstUtils;
import com.itxinfei.xftt.utils.threadlocal.AppThreadLocalUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@SuppressWarnings("all")
public class AppReadBehaviorServiceImpl implements AppReadBehaviorService {

    @Autowired
    private ApBehaviorEntryMapper apBehaviorEntryMapper;

    @Autowired
    private ApReadBehaviorMapper apReadBehaviorMapper;

    @Autowired
    private Sequences sequences;

    @Autowired
    private BehaviorMessageSender behaviorMessageSender;

    @Autowired
    private BehaviorEntryService behaviorEntryService;

    @Override
    public ResponseResult saveReadBehavior(ReadBehaviorDto dto) {

        //获取用户信息，获取设备id
        ApUser user = AppThreadLocalUtils.getUser();
        //根据当前的用户信息或设备id查询行为实体 ap_behavior_entry
        if(user==null&&dto.getEquipmentId()==null){
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_REQUIRE);
        }
        Long userId = null;
        if(user!=null){
            userId=user.getId();
        }
        //行为实体不存在时自动创建，避免新用户首次行为上报报“无效参数”
        ApBehaviorEntry apBehaviorEntry = behaviorEntryService.ensureEntry(userId, dto.getEquipmentId());
        //查询
        ApReadBehavior apReadBehavior = apReadBehaviorMapper.selectByEntryId(BurstUtils.groudOne(apBehaviorEntry.getId()), apBehaviorEntry.getId(), dto.getArticleId());
        boolean isInsert = false;
        if(apReadBehavior==null){
            isInsert = true;
            apReadBehavior= new ApReadBehavior();
            apReadBehavior.setId(sequences.sequenceApReadBehavior());
        }
        apReadBehavior.setEntryId(apBehaviorEntry.getId());
        apReadBehavior.setCount(dto.getCount());
        apReadBehavior.setPercentage(dto.getPercentage());
        apReadBehavior.setLoadDuration(dto.getLoadDuration());
        apReadBehavior.setArticleId(dto.getArticleId());
        apReadBehavior.setUpdatedTime(new Date());
        apReadBehavior.setCreatedTime(new Date());
        apReadBehavior.setReadDuration(dto.getReadDuration());
        apReadBehavior.setBurst(BurstUtils.encrypt(apReadBehavior.getId(),apReadBehavior.getEntryId()));
        int count = 0;
        if(isInsert){
            count= apReadBehaviorMapper.insert(apReadBehavior);
            if(count==1){
                behaviorMessageSender.sendMessagePlus(new UserReadMessage(apReadBehavior),userId,true);
            }
        }else{
            count =apReadBehaviorMapper.update(apReadBehavior);
        }

        return ResponseResult.okResult(count);
    }
}
