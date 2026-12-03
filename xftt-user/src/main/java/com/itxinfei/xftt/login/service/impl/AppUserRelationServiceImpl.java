package com.itxinfei.xftt.login.service.impl;

import com.itxinfei.xftt.common.zookeeper.sequence.Sequences;
import com.itxinfei.xftt.model.article.pojos.ApAuthor;
import com.itxinfei.xftt.model.behavior.dtos.FollowBehaviorDto;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.mappers.app.ApAuthorMapper;
import com.itxinfei.xftt.model.mappers.app.ApUserFanMapper;
import com.itxinfei.xftt.model.mappers.app.ApUserFollowMapper;
import com.itxinfei.xftt.model.mappers.app.ApUserMapper;
import com.itxinfei.xftt.model.user.dtos.UserRelationDto;
import com.itxinfei.xftt.model.user.pojos.ApUser;
import com.itxinfei.xftt.model.user.pojos.ApUserFan;
import com.itxinfei.xftt.model.user.pojos.ApUserFollow;
import com.itxinfei.xftt.login.service.AppFollowBehaviorService;
import com.itxinfei.xftt.login.service.AppUserMessageService;
import com.itxinfei.xftt.login.service.AppUserRelationService;
import com.itxinfei.xftt.model.user.enums.MessageType;
import com.itxinfei.xftt.utils.common.BurstUtils;
import com.itxinfei.xftt.utils.threadlocal.AppThreadLocalUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@SuppressWarnings("all")
public class AppUserRelationServiceImpl implements AppUserRelationService {

    private static final Logger log = LoggerFactory.getLogger(AppUserRelationServiceImpl.class);

    @Autowired
    private ApAuthorMapper apAuthorMapper;

    @Override
    public ResponseResult follow(UserRelationDto dto) {
        if(dto.getOperation()==null || dto.getOperation() < 0 || dto.getOperation()>1){
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_REQUIRE,"无效的operation参数");
        }

        //获取到followId
        Integer followId = dto.getUserId();
        if(followId==null && dto.getAuthorId()==null){
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_REQUIRE,"followId或authorId不能同时为空");
        }else if (followId ==null){
            ApAuthor apAuthor = apAuthorMapper.selectById(dto.getAuthorId());
            if(apAuthor!=null){
                followId =  apAuthor.getUserId().intValue();
            }
        }
        if(followId==null){
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST,"关注人不存在");
        }else{
            //判断当前用户是否已经关注
            ApUser user = AppThreadLocalUtils.getUser();
            if(user!=null){
                if(dto.getOperation()==0){
                    //关注操作
                    //保存ap_user_follow  ap_user_fan  保存关注的行为
                    return followByUserId(user,followId,dto.getArticleId());
                }else{
                    //取消关注
                    //删除ap_user_follow  ap_user_fan
                    return followCancelByUserId(user,followId);

                }
            }else{
                return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            }

        }
    }

    @Autowired
    private ApUserMapper apUserMapper;

    @Autowired
    private ApUserFollowMapper apUserFollowMapper;

    @Autowired
    private ApUserFanMapper apUserFanMapper;

    @Autowired
    private Sequences sequences;

    @Autowired
    private AppFollowBehaviorService appFollowBehaviorService;

    @Autowired
    private AppUserMessageService appUserMessageService;

    /**
     * 处理关注的逻辑
     * 保存ap_user_follow  ap_user_fan  保存关注的行为
     * @param user
     * @param followId
     * @param authorId
     * @return
     */
    private ResponseResult followByUserId(ApUser user, Integer followId, Integer articleId) {
        //判断用户是否存在
        ApUser apUser = apUserMapper.selectById(followId);
        if(apUser==null){
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST,"关注用户不存在");
        }
        ApUserFollow apUserFollow = apUserFollowMapper.selectByFollowId(BurstUtils.groudOne(user.getId()), user.getId(), followId);
        if(apUserFollow==null){
            ApUserFan apUserFan = apUserFanMapper.selectByFansId(BurstUtils.groudOne(followId), followId, user.getId());
            if(apUserFan==null){
                apUserFan= new ApUserFan();
                apUserFan.setId(sequences.sequenceApUserFan());
                apUserFan.setUserId(followId);
                apUserFan.setFansId(user.getId());
                apUserFan.setFansName(user.getName());
                apUserFan.setLevel((short) 0);
                apUserFan.setIsDisplay(true);
                apUserFan.setIsShieldComment(false);
                apUserFan.setIsShieldLetter(false);
                apUserFan.setBurst(BurstUtils.encrypt(apUserFan.getId(), apUserFan.getUserId()));
                apUserFanMapper.insert(apUserFan);
            }
            apUserFollow= new ApUserFollow();
            apUserFollow.setId(sequences.sequenceApUserFollow());
            apUserFollow.setUserId(user.getId());
            apUserFollow.setFollowId(followId);
            apUserFollow.setFollowName(apUser.getName());
            apUserFollow.setCreatedTime(new Date());
            apUserFollow.setLevel((short) 0);
            apUserFollow.setIsNotice(true);
            apUserFollow.setBurst(BurstUtils.encrypt(apUserFollow.getId(),apUserFollow.getUserId()));
            //记录用户关注的行为
            FollowBehaviorDto dto = new FollowBehaviorDto();
            dto.setFollowId(followId);
            dto.setArticleId(articleId);

            appFollowBehaviorService.saveFollowBehavior(dto);
            int insert = apUserFollowMapper.insert(apUserFollow);
            //消息通知：被关注者收到「xxx 关注了你」
            notifyMessage(followId, user.getId(), MessageType.FOLLOW, null);
            return ResponseResult.okResult(insert);

        }else{
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST,"已关注");
        }
    }

    /**
     * 处理取消关注的逻辑
     * @param user
     * @param followId
     * @return
     */
    private ResponseResult followCancelByUserId(ApUser user, Integer followId) {
        ApUserFollow apUserFollow = apUserFollowMapper.selectByFollowId(BurstUtils.groudOne(user.getId()), user.getId(), followId);
        if(apUserFollow==null){
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST,"未关注");
        }else{
            ApUserFan apUserFan = apUserFanMapper.selectByFansId(BurstUtils.groudOne(followId), followId, user.getId());
            if(apUserFan!=null){
                apUserFanMapper.deleteByFansId(BurstUtils.groudOne(followId),followId,user.getId());
            }
            int count = apUserFollowMapper.deleteByFollowId(BurstUtils.groudOne(user.getId()), user.getId(), followId);
            //消息通知：被关注者收到「xxx 取消了对你的关注」
            notifyMessage(followId, user.getId(), MessageType.CANCEL_FOLLOW, null);
            return ResponseResult.okResult(count);
        }

    }

    /** 发消息给接收人，失败不影响关注主流程 */
    private void notifyMessage(Integer receiverId, Long senderId, int type, String content) {
        if (receiverId == null || senderId == null || receiverId.longValue() == senderId.longValue()) {
            return;
        }
        try {
            appUserMessageService.saveMessage(receiverId.longValue(), senderId.intValue(), type, content);
        } catch (Exception e) {
            log.warn("save user message failed receiver={} sender={} type={}", receiverId, senderId, type, e);
        }
    }





}
