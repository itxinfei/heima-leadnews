package com.itxinfei.xftt.article.service.impl;

import com.itxinfei.xftt.article.service.AppArticleInfoService;
import com.itxinfei.xftt.model.article.dtos.ArticleInfoDto;
import com.itxinfei.xftt.model.article.pojos.ApArticle;
import com.itxinfei.xftt.model.article.pojos.ApArticleConfig;
import com.itxinfei.xftt.model.article.pojos.ApArticleContent;
import com.itxinfei.xftt.model.article.pojos.ApAuthor;
import com.itxinfei.xftt.model.article.pojos.ApCollection;
import com.itxinfei.xftt.model.behavior.pojos.ApBehaviorEntry;
import com.itxinfei.xftt.model.behavior.pojos.ApLikesBehavior;
import com.itxinfei.xftt.model.behavior.pojos.ApUnlikesBehavior;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.mappers.app.*;
import com.itxinfei.xftt.model.user.pojos.ApUser;
import com.itxinfei.xftt.model.user.pojos.ApUserFollow;
import com.itxinfei.xftt.utils.common.BurstUtils;
import com.itxinfei.xftt.utils.common.IdsUtils;
import com.itxinfei.xftt.utils.common.ZipUtils;
import com.itxinfei.xftt.utils.threadlocal.AppThreadLocalUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@SuppressWarnings("all")
public class AppArticleInfoServiceImpl implements AppArticleInfoService {

    /** 数字 ID 混淆输出（与 IdEncrypt 序列化契约一致） */
    private String encryptId(Number id) {
        if (id == null) {
            return null;
        }
        try {
            return IdsUtils.encryptNumber(id.longValue());
        } catch (Exception e) {
            return String.valueOf(id);
        }
    }


    @Autowired
    private ApArticleConfigMapper apArticleConfigMapper;

    @Autowired
    private ApArticleContentMapper apArticleContentMapper;

    @Autowired
    private ApArticleMapper apArticleMapper;

    @Override
    public ResponseResult getArticleInfo(Integer articleId) {

        if(articleId ==null || articleId < 1){
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }

        Map<String,Object> data = new HashMap<>();

        //根据文章id查询config的信息
        ApArticleConfig apArticleConfig = apArticleConfigMapper.selectByArticleId(articleId);
        //判断当前文章是否删除
        if(apArticleConfig==null){
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }else if(!apArticleConfig.getIsDelete()){
            ApArticleContent apArticleContent = apArticleContentMapper.selectByArticleId(articleId);
            String content = ZipUtils.gunzip(apArticleContent.getContent());
            apArticleContent.setContent(content);
            data.put("content",apArticleContent);
        }
        //聚合 ap_article 基础信息（标题/作者/阅读数等），供前端详情页回显
        ApArticle apArticle = apArticleMapper.selectById(articleId.longValue());
        if(apArticle != null){
            data.put("article",apArticle);
            // APP-F19：作者行信息（头像/昵称）与相关推荐列表
            data.put("author", buildAuthorInfo(apArticle.getAuthorId()));
            data.put("relatedArticles", buildRelatedArticles(apArticle));
        }
        data.put("config",apArticleConfig);

        return ResponseResult.okResult(data);
    }

    @Override
    public ResponseResult getArticleDetail(Integer articleId) {
        if(articleId == null || articleId < 1){
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }

        ApArticleConfig apArticleConfig = apArticleConfigMapper.selectByArticleId(articleId);
        if(apArticleConfig == null || apArticleConfig.getIsDelete()){
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }

        ApArticle apArticle = apArticleMapper.selectById(articleId.longValue());
        if(apArticle == null){
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }

        Map<String,Object> data = new HashMap<>();
        // ID 统一按 IdEncrypt 契约输出加密串，供前端回传给行为/收藏等接口
        data.put("id",encryptId(apArticle.getId()));
        data.put("title",apArticle.getTitle());
        data.put("authorId",encryptId(apArticle.getAuthorId()));
        data.put("authorName",apArticle.getAuthorName());
        data.put("channelId",encryptId(apArticle.getChannelId()));
        data.put("channelName",apArticle.getChannelName());
        data.put("images",apArticle.getImages());
        data.put("labels",apArticle.getLabels());
        data.put("likes",apArticle.getLikes());
        data.put("collection",apArticle.getCollection());
        data.put("comment",apArticle.getComment());
        data.put("views",apArticle.getViews());
        data.put("publishTime",apArticle.getPublishTime());
        data.put("createdTime",apArticle.getCreatedTime());
        data.put("isComment",apArticleConfig.getIsComment());
        data.put("isForward",apArticleConfig.getIsForward());
        data.put("isDown",apArticleConfig.getIsDown());
        ApArticleContent apArticleContent = apArticleContentMapper.selectByArticleId(articleId);
        data.put("content",apArticleContent != null ? ZipUtils.gunzip(apArticleContent.getContent()) : "");
        //APP-F19：Vue3 主线详情页同样复用作者行与相关推荐，避免前端再调一次 load_article_info
        data.put("author", buildAuthorInfo(apArticle.getAuthorId()));
        data.put("relatedArticles", buildRelatedArticles(apArticle));

        return ResponseResult.okResult(data);
    }

    /** APP-F19：组装作者行信息（作者名 + APP 账号头像） */
    private Map<String, Object> buildAuthorInfo(Long authorId) {
        Map<String, Object> author = new HashMap<>();
        if (authorId == null) {
            return author;
        }
        ApAuthor apAuthor = apAuthorMapper.selectById(authorId.intValue());
        if (apAuthor == null) {
            return author;
        }
        author.put("id", encryptId(apAuthor.getId()));
        author.put("name", apAuthor.getName());
        String avatar = null;
        if (apAuthor.getUserId() != null) {
            ApUser user = apUserMapper.selectById(apAuthor.getUserId().intValue());
            if (user != null) {
                avatar = user.getImage();
            }
        }
        author.put("avatar", avatar);
        return author;
    }

    /** APP-F19：相关推荐（同频道最新 6 篇，ID 按契约加密输出） */
    private List<Map<String, Object>> buildRelatedArticles(ApArticle apArticle) {
        List<ApArticle> list = apArticleMapper.selectRelated(
                apArticle.getChannelId(), apArticle.getId(), 6);
        List<Map<String, Object>> result = new ArrayList<>();
        if (list == null) {
            return result;
        }
        for (ApArticle item : list) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", encryptId(item.getId()));
            map.put("title", item.getTitle());
            map.put("authorId", encryptId(item.getAuthorId()));
            map.put("authorName", item.getAuthorName());
            map.put("images", item.getImages());
            map.put("comment", item.getComment());
            map.put("views", item.getViews());
            map.put("publishTime", item.getPublishTime());
            result.add(map);
        }
        return result;
    }

    @Autowired
    private ApBehaviorEntryMapper apBehaviorEntryMapper;

    @Autowired
    private ApCollectionMapper apCollectionMapper;

    @Autowired
    private ApLikesBehaviorMapper apLikesBehaviorMapper;

    @Autowired
    private ApUnlikesBehaviorMapper apUnlikesBehaviorMapper;

    @Autowired
    private ApAuthorMapper apAuthorMapper;

    @Autowired
    private ApUserFollowMapper apUserFollowMapper;

    @Autowired
    private ApUserMapper apUserMapper;

    @Override
    public ResponseResult loadArticleBehavior(ArticleInfoDto dto) {
        ApUser user = AppThreadLocalUtils.getUser();
        //用户与设备不能同时为空
        if(user==null && dto.getEquipmentId()==null){
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_REQUIRE);
        }
        //1，通过equipmentId或用户id查看行为实体  --->entryId
        Long userId = null;
        if(user!=null){
            userId = user.getId();
        }
        ApBehaviorEntry apBehaviorEntry = apBehaviorEntryMapper.selectByUserIdOrEquipemntId(userId, dto.getEquipmentId());
        //无行为实体（未登录且无设备记录）时直接返回全 false，避免空指针
        if(apBehaviorEntry == null){
            Map<String,Object> empty = new HashMap<>();
            empty.put("isfollow",false);
            empty.put("islike",false);
            empty.put("isunlike",false);
            empty.put("iscollection",false);
            return ResponseResult.okResult(empty);
        }

        boolean isUnlike = false,isLike = false,isCollection = false,isFollow=false;
        String burst = BurstUtils.groudOne(apBehaviorEntry.getId());

        //2，收藏状态：按登录用户维度查询（与收藏上报、collections 列表口径一致，APP-F10）
        if (user != null) {
            ApCollection apCollection = apCollectionMapper.selectForEntryId(
                    BurstUtils.groudOne(user.getId()), user.getId().intValue(),
                    dto.getArticleId(), ApCollection.Type.ARTICLE.getCode());
            if (apCollection != null) {
                isCollection = true;
            }
        }
        // 3，通过entryId和articleId去查看点赞表，看是否有数据，有数据就说明已经点赞，否则就是没有点赞
        ApLikesBehavior apLikesBehavior = apLikesBehaviorMapper.selectLastLike(burst, apBehaviorEntry.getId(), dto.getArticleId(), ApCollection.Type.ARTICLE.getCode());
        if(apLikesBehavior!=null && apLikesBehavior.getOperation() == ApLikesBehavior.Operation.LIKE.getCode()){
            isLike = true;
        }
        //4，通过entryId和articleId去查看不喜欢表，看是否有数据，有数据就说明不喜欢，否则就是喜欢
        ApUnlikesBehavior apUnlikesBehavior = apUnlikesBehaviorMapper.selectLastUnLike(apBehaviorEntry.getId(), dto.getArticleId());
        if(apUnlikesBehavior!=null && apUnlikesBehavior.getType()==ApUnlikesBehavior.Type.UNLIKE.getCode()){
            isUnlike = true;
        }

        //5，通过authorId去app的id  userId(app账号信息id)
        ApAuthor apAuthor = apAuthorMapper.selectById(dto.getAuthorId());
        //查看关注表，根据当前登录人的userId与作者的app账号id去查询，如果有数据，就说明已经关注，没有则说明没有关注
        if(user!=null && apAuthor!=null && apAuthor.getUserId()!=null){
            ApUserFollow apUserFollow = apUserFollowMapper.selectByFollowId(BurstUtils.groudOne(user.getId()), user.getId(), apAuthor.getUserId().intValue());
            if(apUserFollow!=null){
                isFollow=true;
            }
        }
        Map<String,Object> data = new HashMap<>();
        data.put("isfollow",isFollow);
        data.put("islike",isLike);
        data.put("isunlike",isUnlike);
        data.put("iscollection",isCollection);

        return ResponseResult.okResult(data);
    }
}
