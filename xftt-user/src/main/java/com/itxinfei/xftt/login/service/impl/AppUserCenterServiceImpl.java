package com.itxinfei.xftt.login.service.impl;

import com.itxinfei.xftt.common.zookeeper.sequence.Sequences;
import com.itxinfei.xftt.login.service.AppUserCenterService;
import com.itxinfei.xftt.model.article.pojos.ApArticle;
import com.itxinfei.xftt.model.article.pojos.ApCollection;
import com.itxinfei.xftt.model.common.dtos.PageResponseResult;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.mappers.app.ApArticleMapper;
import com.itxinfei.xftt.model.mappers.app.ApCollectionMapper;
import com.itxinfei.xftt.model.mappers.app.ApUserMapper;
import com.itxinfei.xftt.model.mappers.app.ApUserFanMapper;
import com.itxinfei.xftt.model.mappers.app.ApUserFollowMapper;
import com.itxinfei.xftt.model.mappers.app.ApUserRealnameMapper;
import com.itxinfei.xftt.model.user.dtos.CertificationDto;
import com.itxinfei.xftt.model.user.dtos.CollectionDto;
import com.itxinfei.xftt.model.user.dtos.ProfileDto;
import com.itxinfei.xftt.model.user.pojos.ApUser;
import com.itxinfei.xftt.model.user.pojos.ApUserFan;
import com.itxinfei.xftt.model.user.pojos.ApUserFollow;
import com.itxinfei.xftt.model.user.pojos.ApUserRealname;
import com.itxinfei.xftt.utils.common.BurstUtils;
import com.itxinfei.xftt.utils.common.IdsUtils;
import com.itxinfei.xftt.utils.threadlocal.AppThreadLocalUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 用户中心（BE-F03）：关注/粉丝/收藏分页，数据按当前登录用户分片路由
 */
@Service
@SuppressWarnings("all")
public class AppUserCenterServiceImpl implements AppUserCenterService {

    private static final Logger log = LoggerFactory.getLogger(AppUserCenterServiceImpl.class);

    /** 身份证：17 位数字 + 末位数字或 X */
    private static final Pattern ID_CARD_PATTERN = Pattern.compile("^\\d{17}[\\dXx]$");

    @Autowired
    private ApUserFollowMapper apUserFollowMapper;

    @Autowired
    private ApUserFanMapper apUserFanMapper;

    @Autowired
    private ApCollectionMapper apCollectionMapper;

    @Autowired
    private ApArticleMapper apArticleMapper;

    @Autowired
    private Sequences sequences;

    @Autowired
    private ApUserMapper apUserMapper;

    @Autowired
    private ApUserRealnameMapper apUserRealnameMapper;

    @Override
    public ResponseResult follows(Integer page, Integer size) {
        ApUser user = requireLogin();
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        int[] ps = normalize(page, size);
        String burst = BurstUtils.groudOne(user.getId());
        List<ApUserFollow> rows = apUserFollowMapper.selectFollowsByUserId(burst, user.getId(), (ps[0] - 1) * ps[1], ps[1]);
        int total = apUserFollowMapper.countByUserId(burst, user.getId());
        PageResponseResult result = new PageResponseResult(ps[0], ps[1], total);
        result.setData(rows);
        return result;
    }

    @Override
    public ResponseResult fans(Integer page, Integer size) {
        ApUser user = requireLogin();
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        int[] ps = normalize(page, size);
        String burst = BurstUtils.groudOne(user.getId());
        List<ApUserFan> rows = apUserFanMapper.selectFansByUserId(burst, user.getId().intValue(), (ps[0] - 1) * ps[1], ps[1]);
        int total = apUserFanMapper.countFansByUserId(burst, user.getId().intValue());
        PageResponseResult result = new PageResponseResult(ps[0], ps[1], total);
        result.setData(rows);
        return result;
    }

    @Override
    public ResponseResult collections(Integer page, Integer size) {
        ApUser user = requireLogin();
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        int[] ps = normalize(page, size);
        String burst = BurstUtils.groudOne(user.getId());
        List<ApCollection> rows = apCollectionMapper.selectCollectionsByEntry(burst, user.getId().intValue(),
                ApCollection.Type.ARTICLE.getCode(), (ps[0] - 1) * ps[1], ps[1]);
        int total = apCollectionMapper.countCollectionsByEntry(burst, user.getId().intValue(), ApCollection.Type.ARTICLE.getCode());
        // 补充文章基础信息（标题/封面），供收藏列表展示
        List<Map<String, Object>> data = new ArrayList<>();
        for (ApCollection row : rows) {
            Map<String, Object> item = new HashMap<>();
            //文章 ID 按 IdEncrypt 契约输出，供前端跳转详情/上报行为
            try {
                item.put("articleId", IdsUtils.encryptNumber(row.getEntryId().longValue()));
            } catch (Exception e) {
                item.put("articleId", row.getEntryId());
            }
            item.put("collectionTime", row.getCollectionTime());
            ApArticle article = apArticleMapper.selectById(row.getEntryId().longValue());
            if (article != null) {
                item.put("title", article.getTitle());
                item.put("images", article.getImages());
                item.put("authorName", article.getAuthorName());
                //作者 ID 同样按契约加密，供详情页关注按钮使用
                try {
                    item.put("authorId", IdsUtils.encryptNumber(article.getAuthorId()));
                } catch (Exception e) {
                    item.put("authorId", article.getAuthorId());
                }
                item.put("publishTime", article.getPublishTime());
            }
            data.add(item);
        }
        PageResponseResult result = new PageResponseResult(ps[0], ps[1], total);
        result.setData(data);
        return result;
    }

    @Override
    public ResponseResult collection(CollectionDto dto) {
        ApUser user = requireLogin();
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        if (dto.getArticleId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_REQUIRE, "articleId不能为空");
        }
        Short operation = dto.getOperation();
        if (operation == null || operation < 0 || operation > 1) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "无效的operation参数");
        }
        ApArticle article = apArticleMapper.selectById(dto.getArticleId().longValue());
        if (article == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "文章不存在");
        }
        String burst = BurstUtils.groudOne(user.getId());
        Integer objectId = user.getId().intValue();
        if (operation == 0) {
            //收藏：已收藏则直接返回，避免重复插入
            ApCollection exist = apCollectionMapper.selectForEntryId(burst, objectId, dto.getArticleId(), ApCollection.Type.ARTICLE.getCode());
            if (exist != null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST, "已收藏");
            }
            ApCollection entity = new ApCollection();
            entity.setId(sequences.sequenceApCollection());
            entity.setBehaviorEntryId(objectId);
            entity.setEntryId(dto.getArticleId());
            entity.setType(ApCollection.Type.ARTICLE.getCode());
            entity.setCollectionTime(new Date());
            entity.setPublishedTime(article.getPublishTime());
            entity.setBurst(BurstUtils.encrypt(entity.getId(), user.getId()));
            return ResponseResult.okResult(apCollectionMapper.insert(entity));
        }
        //取消收藏
        int rows = apCollectionMapper.deleteForEntryId(burst, objectId, dto.getArticleId(), ApCollection.Type.ARTICLE.getCode());
        return rows > 0
                ? ResponseResult.okResult(rows)
                : ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "未收藏");
    }

    @Override
    public ResponseResult userCenter() {
        ApUser user = requireLogin();
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        String burst = BurstUtils.groudOne(user.getId());
        Map<String, Object> data = new HashMap<>();
        data.put("follows", apUserFollowMapper.countByUserId(burst, user.getId()));
        data.put("fans", apUserFanMapper.countFansByUserId(burst, user.getId().intValue()));
        data.put("collections", apCollectionMapper.countCollectionsByEntry(burst, user.getId().intValue(), ApCollection.Type.ARTICLE.getCode()));
        // APP-F12：当前用户资料（头像/昵称/认证状态），供“我的”页头部与资料编辑回显
        Map<String, Object> profile = new HashMap<>();
        try {
            profile.put("id", IdsUtils.encryptNumber(user.getId()));
        } catch (Exception e) {
            profile.put("id", user.getId());
        }
        profile.put("name", user.getName());
        profile.put("image", user.getImage());
        profile.put("phone", user.getPhone());
        profile.put("sex", user.getSex());
        profile.put("isCertification", user.getIsCertification());
        profile.put("isIdentityAuthentication", user.getIsIdentityAuthentication());
        data.put("user", profile);
        return ResponseResult.okResult(data);
    }

    @Override
    public ResponseResult updateProfile(ProfileDto dto) {
        ApUser user = requireLogin();
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        ApUser update = new ApUser();
        update.setId(user.getId());
        update.setName(dto.getName());
        update.setImage(dto.getImage());
        update.setSex(dto.getSex());
        int rows = apUserMapper.updateProfile(update);
        return rows > 0
                ? ResponseResult.okResult(null)
                : ResponseResult.errorResult(AppHttpCodeEnum.SERVER_ERROR, "资料更新失败");
    }

    @Override
    public ResponseResult submitCertification(CertificationDto dto) {
        ApUser user = requireLogin();
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        if (dto == null || dto.getName() == null || dto.getName().trim().isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_REQUIRE, "请输入真实姓名");
        }
        String idCard = dto.getIdCard() == null ? "" : dto.getIdCard().trim().toUpperCase();
        if (!ID_CARD_PATTERN.matcher(idCard).matches()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "请输入正确的身份证号");
        }
        Integer status = apUserMapper.selectCertificationById(user.getId().intValue());
        if (status != null && status == 1) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "认证审核中，请耐心等待");
        }
        if (status != null && status == 2) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST, "已完成实名认证");
        }
        // 认证明细落 ap_user_realname（新增 max+1，避免依赖 ZK 序列），并同步 ap_user.is_certification=1
        Integer userId = user.getId().intValue();
        String realName = dto.getName().trim();
        ApUserRealname exist = apUserRealnameMapper.selectByUserId(userId);
        Date now = new Date();
        if (exist == null) {
            ApUserRealname entity = new ApUserRealname();
            Integer maxId = apUserRealnameMapper.selectMaxId();
            entity.setId(maxId == null ? 1 : maxId + 1);
            entity.setUserId(userId);
            entity.setName(realName);
            entity.setIdno(idCard);
            entity.setStatus((short) 1);
            entity.setCreatedTime(now);
            entity.setSubmitedTime(now);
            entity.setUpdatedTime(now);
            apUserRealnameMapper.insert(entity);
        } else {
            ApUserRealname update = new ApUserRealname();
            update.setId(exist.getId());
            update.setName(realName);
            update.setIdno(idCard);
            update.setStatus((short) 1);
            update.setSubmitedTime(now);
            update.setUpdatedTime(now);
            apUserRealnameMapper.updateForSubmit(update);
        }
        log.info("用户提交实名认证 userId={} name={} idCard={}", userId, realName, maskIdCard(idCard));
        int rows = apUserMapper.updateCertification(userId, 1);
        return rows > 0
                ? ResponseResult.okResult(null)
                : ResponseResult.errorResult(AppHttpCodeEnum.SERVER_ERROR, "认证提交失败");
    }

    /** 身份证脱敏：保留前 6 位与后 4 位 */
    private String maskIdCard(String idCard) {
        if (idCard.length() < 10) {
            return "***";
        }
        return idCard.substring(0, 6) + "********" + idCard.substring(idCard.length() - 4);
    }

    private ApUser requireLogin() {
        return AppThreadLocalUtils.getUser();
    }

    private int[] normalize(Integer page, Integer size) {
        int p = (page == null || page < 1) ? 1 : page;
        int s = (size == null || size < 1 || size > 100) ? 10 : size;
        return new int[]{p, s};
    }
}
