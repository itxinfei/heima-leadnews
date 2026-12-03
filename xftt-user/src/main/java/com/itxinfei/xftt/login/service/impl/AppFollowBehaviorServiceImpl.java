package com.itxinfei.xftt.login.service.impl;

import com.itxinfei.xftt.model.behavior.dtos.FollowBehaviorDto;
import com.itxinfei.xftt.model.behavior.pojos.ApBehaviorEntry;
import com.itxinfei.xftt.model.behavior.pojos.ApFollowBehavior;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.mappers.app.ApBehaviorEntryMapper;
import com.itxinfei.xftt.model.mappers.app.ApFollowBehaviorMapper;
import com.itxinfei.xftt.model.user.pojos.ApUser;
import com.itxinfei.xftt.common.zookeeper.sequence.Sequences;
import com.itxinfei.xftt.login.service.AppFollowBehaviorService;
import com.itxinfei.xftt.utils.threadlocal.AppThreadLocalUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@SuppressWarnings("all")
public class AppFollowBehaviorServiceImpl implements AppFollowBehaviorService {

    @Autowired
    private ApBehaviorEntryMapper apBehaviorEntryMapper;

    @Autowired
    private ApFollowBehaviorMapper apFollowBehaviorMapper;

    @Autowired
    private Sequences sequences;

    @Override
    // 关注行为随主流程同步落库：@Async 方法返回值只能是 void/Future，且异步线程丢失登录上下文
    public ResponseResult saveFollowBehavior(FollowBehaviorDto dto) {
//        int a = 1/0;
        ApUser user = AppThreadLocalUtils.getUser();
        if(user==null &&dto.getEquipmentId()==null){
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_REQUIRE);
        }
        Long userId = null;
        if(user!=null){
            userId = user.getId();
        }
        ApBehaviorEntry apBehaviorEntry = apBehaviorEntryMapper.selectByUserIdOrEquipemntId(userId, dto.getEquipmentId());
        if(apBehaviorEntry==null){
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }
        //保存行为
        ApFollowBehavior alb = new ApFollowBehavior();
        alb.setId(sequences.sequenceApFollowBehavior());
        alb.setEntryId(apBehaviorEntry.getId());
        alb.setArticleId(dto.getArticleId());
        alb.setFollowId(dto.getFollowId());
        alb.setCreatedTime(new Date());
        int insert = apFollowBehaviorMapper.insert(alb);
        return ResponseResult.okResult(insert);
    }
}
