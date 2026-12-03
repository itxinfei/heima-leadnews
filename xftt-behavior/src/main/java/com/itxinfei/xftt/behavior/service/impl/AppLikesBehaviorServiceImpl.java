package com.itxinfei.xftt.behavior.service.impl;

import com.itxinfei.xftt.behavior.kafka.BehaviorMessageSender;
import com.itxinfei.xftt.behavior.service.AppLikesBehaviorService;
import com.itxinfei.xftt.behavior.service.BehaviorEntryService;
import com.itxinfei.xftt.common.kafka.messages.behavior.UserLikesMessage;
import com.itxinfei.xftt.common.web.inner.InnerMessageClient;
import com.itxinfei.xftt.common.zookeeper.sequence.Sequences;
import com.itxinfei.xftt.model.article.pojos.ApArticle;
import com.itxinfei.xftt.model.article.pojos.ApAuthor;
import com.itxinfei.xftt.model.behavior.dtos.LikesBehaviorDto;
import com.itxinfei.xftt.model.behavior.pojos.ApBehaviorEntry;
import com.itxinfei.xftt.model.behavior.pojos.ApLikesBehavior;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.mappers.app.ApBehaviorEntryMapper;
import com.itxinfei.xftt.model.mappers.app.ApLikesBehaviorMapper;
import com.itxinfei.xftt.model.mappers.app.ApArticleMapper;
import com.itxinfei.xftt.model.mappers.app.ApAuthorMapper;
import com.itxinfei.xftt.model.user.enums.MessageType;
import com.itxinfei.xftt.model.user.pojos.ApUser;
import com.itxinfei.xftt.utils.common.BurstUtils;
import com.itxinfei.xftt.utils.threadlocal.AppThreadLocalUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@SuppressWarnings("all")
public class AppLikesBehaviorServiceImpl implements AppLikesBehaviorService {

    private static final Logger log = LoggerFactory.getLogger(AppLikesBehaviorServiceImpl.class);

    @Autowired
    private ApBehaviorEntryMapper apBehaviorEntryMapper;

    @Autowired
    private ApLikesBehaviorMapper apLikesBehaviorMapper;

    @Autowired
    private Sequences sequences;

    @Autowired
    private BehaviorMessageSender behaviorMessageSender;

    @Autowired
    private BehaviorEntryService behaviorEntryService;

    @Autowired
    private ApArticleMapper apArticleMapper;

    @Autowired
    private ApAuthorMapper apAuthorMapper;

    @Autowired
    private InnerMessageClient innerMessageClient;

    @Override
    public ResponseResult saveLikesBehavior(LikesBehaviorDto dto) {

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
        ApLikesBehavior alb = new ApLikesBehavior();
        alb.setId(sequences.sequenceApLikes());
        alb.setBehaviorEntryId(apBehaviorEntry.getId());
        alb.setCreatedTime(new Date());
        alb.setEntryId(dto.getEntryId());
        alb.setType(dto.getType());
        alb.setOperation(dto.getOperation());
        alb.setBurst(BurstUtils.encrypt(alb.getId(),alb.getBehaviorEntryId()));

        int insert = apLikesBehaviorMapper.insert(alb);
        if(insert==1){
            if(alb.getOperation()==ApLikesBehavior.Operation.LIKE.getCode()){
                behaviorMessageSender.sendMessagePlus(new UserLikesMessage(alb),userId,true);
            }else if(alb.getOperation()==ApLikesBehavior.Operation.CANCEL.getCode()){
                behaviorMessageSender.sendMessageReduce(new UserLikesMessage(alb),userId,true);
            }
            //消息通知：点赞/取消点赞文章时告知文章作者（仅 type=0 文章）
            notifyArticleLike(alb, userId);
        }
        return ResponseResult.okResult(insert);
    }

    /**
     * 文章被点赞/取消点赞时给作者发消息；失败不影响行为上报主流程
     */
    private void notifyArticleLike(ApLikesBehavior alb, Long userId) {
        if (alb.getEntryId() == null || userId == null) {
            return;
        }
        if (alb.getType() == null || alb.getType() != 0) {
            return;
        }
        try {
            ApArticle article = apArticleMapper.selectById(alb.getEntryId().longValue());
            if (article == null || article.getAuthorId() == null) {
                return;
            }
            ApAuthor author = apAuthorMapper.selectById(article.getAuthorId().intValue());
            if (author == null || author.getUserId() == null) {
                return;
            }
            Long receiver = author.getUserId();
            if (receiver.equals(userId)) {
                return;
            }
            int type = alb.getOperation() == ApLikesBehavior.Operation.LIKE.getCode()
                    ? MessageType.LIKE_ARTICLE : MessageType.CANCEL_LIKE_ARTICLE;
            innerMessageClient.save(receiver, userId.intValue(), type, null);
        } catch (Exception e) {
            log.warn("notify article like failed entryId={} userId={}", alb.getEntryId(), userId, e);
        }
    }
}
