package com.itxinfei.xftt.behavior.service.impl;

import com.itxinfei.xftt.behavior.service.AppShowBehaviorService;
import com.itxinfei.xftt.behavior.service.BehaviorEntryService;
import com.itxinfei.xftt.common.zookeeper.sequence.Sequences;
import com.itxinfei.xftt.model.behavior.dtos.ShowBehaviorDto;
import com.itxinfei.xftt.model.behavior.pojos.ApBehaviorEntry;
import com.itxinfei.xftt.model.behavior.pojos.ApShowBehavior;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.mappers.app.ApBehaviorEntryMapper;
import com.itxinfei.xftt.model.mappers.app.ApShowBehaviorMapper;
import com.itxinfei.xftt.model.user.pojos.ApUser;
import com.itxinfei.xftt.utils.threadlocal.AppThreadLocalUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@SuppressWarnings("all")
public class AppShowBehaviorServiceImpl implements AppShowBehaviorService {

    @Autowired
    private ApBehaviorEntryMapper apBehaviorEntryMapper;

    @Autowired
    private ApShowBehaviorMapper apShowBehaviorMapper;

    @Autowired
    private BehaviorEntryService behaviorEntryService;

    @Autowired
    private Sequences sequences;

    @Override
    public ResponseResult saveShowBehavior(ShowBehaviorDto dto) {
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
        //获取前台传递过来的文章列表id
//        List<ApArticle> articleIds = dto.getArticleIds();
        Integer[] articleIds = new Integer[dto.getArticleIds().size()];
        for(int i = 0;i<articleIds.length;i++){
            articleIds[i]=dto.getArticleIds().get(i).getId();
        }
        //根据行为实体id和文章列表id查询app行为表  ap_show_behavior
        List<ApShowBehavior> apShowBehaviors = apShowBehaviorMapper.selectListByEntryIdAndArticleIds(apBehaviorEntry.getId(),articleIds);
        //数据的过滤，需要删除表中已经存在的文章id
        List<Integer> integers = new ArrayList<>(Arrays.asList(articleIds));
        if(!apShowBehaviors.isEmpty()){
            apShowBehaviors.forEach(itemm->{
                Integer articleId = itemm.getArticleId();
                integers.remove(articleId);
            });
        }
        //保存操作（逐条插入，主键走 ZK 序列）
        for (Integer articleId : integers) {
            ApShowBehavior behavior = new ApShowBehavior();
            behavior.setId(sequences.sequenceApShowBehavior().intValue());
            behavior.setEntryId(apBehaviorEntry.getId());
            behavior.setArticleId(articleId);
            apShowBehaviorMapper.insert(behavior);
        }


        return ResponseResult.okResult(0);
    }


}
