package com.itxinfei.xftt.article.controller.v1;

import com.itxinfei.xftt.model.article.pojos.ApComment;
import com.itxinfei.xftt.model.article.pojos.ApCommentRepay;
import com.itxinfei.xftt.model.article.pojos.ApArticle;
import com.itxinfei.xftt.model.article.pojos.ApAuthor;
import com.itxinfei.xftt.model.mappers.app.ApCommentRepayMapper;
import com.itxinfei.xftt.model.user.enums.MessageType;
import com.itxinfei.xftt.model.user.pojos.ApUser;
import com.itxinfei.xftt.common.web.inner.InnerMessageClient;
import com.itxinfei.xftt.utils.common.IdsUtils;
import com.itxinfei.xftt.utils.threadlocal.AppThreadLocalUtils;
import com.itxinfei.xftt.common.kafka.KafkaSender;
import com.itxinfei.xftt.common.kafka.messages.UpdateArticleMessage;
import com.itxinfei.xftt.model.mess.app.UpdateArticle;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.mappers.app.ApArticleMapper;
import com.itxinfei.xftt.model.mappers.app.ApAuthorMapper;
import com.itxinfei.xftt.model.mappers.app.ApCommentMapper;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * APP 端文章评论接口
 */
@RestController
@RequestMapping("/api/v1/comment")
public class CommentController {

    private static final Logger log = LoggerFactory.getLogger(CommentController.class);

    @Autowired
    private ApCommentMapper apCommentMapper;

    @Autowired
    private ApCommentRepayMapper apCommentRepayMapper;

    @Autowired
    private KafkaSender kafkaSender;

    @Autowired
    private ApArticleMapper apArticleMapper;

    @Autowired
    private ApAuthorMapper apAuthorMapper;

    @Autowired
    private InnerMessageClient innerMessageClient;

    @GetMapping("/list")
    public ResponseResult list(@RequestParam(value = "article_id", required = false) String articleId,
                               @RequestParam(value = "articleId", required = false) String legacyArticleId) {
        Integer id = decryptId(firstNonBlank(articleId, legacyArticleId));
        if (id == null) {
            return ResponseResult.errorResult(500, "文章ID不能为空");
        }
        List<ApComment> comments = apCommentMapper.selectByEntryId(id);
        return ResponseResult.okResult(comments);
    }

    @PostMapping("/create")
    public ResponseResult create(@RequestBody ApComment comment) {
        if (comment.getEntryId() == null || comment.getContent() == null || comment.getContent().isEmpty()) {
            return ResponseResult.errorResult(500, "评论内容不能为空");
        }
        //已登录时以服务端用户资料为准，避免客户端伪造昵称/作者ID
        ApUser user = AppThreadLocalUtils.getUser();
        if (user != null) {
            comment.setAuthorId(user.getId().intValue());
            comment.setAuthorName(user.getName());
        }
        apCommentMapper.insert(comment);
        //消息通知：文章作者收到「xxx 评论了你的文章」
        notifyArticleComment(comment, user);
        // 评论热度上报：发 COMMENT 增量到 articleUpdateBus，参与热文章计算（HotArticleStreamHandler 已支持 COMMENT 累加）
        if (comment.getEntryId() != null) {
            UpdateArticle ua = new UpdateArticle();
            ua.setType(UpdateArticle.UpdateArticleType.COMMENT);
            ua.setAdd(1);
            ua.setArticleId(comment.getEntryId());
            kafkaSender.sendArticleUpdateBus(new UpdateArticleMessage(ua));
        }
        return ResponseResult.okResult(null);
    }

    @PostMapping("/like")
    public ResponseResult like(@RequestBody ApComment comment) {
        if (comment.getId() == null) {
            return ResponseResult.errorResult(500, "评论ID不能为空");
        }
        apCommentMapper.addLike(comment.getId());
        return ResponseResult.okResult(null);
    }

    /**
     * 发表回复（APP-F13）：commentId 为加密串，按全局契约解密；作者取登录用户
     */
    @PostMapping("/reply")
    public ResponseResult reply(@RequestBody ApCommentRepay reply) {
        if (reply.getCommentId() == null || reply.getContent() == null || reply.getContent().isEmpty()) {
            return ResponseResult.errorResult(500, "回复内容不能为空");
        }
        ApUser user = AppThreadLocalUtils.getUser();
        if (user != null) {
            reply.setAuthorId(user.getId().intValue());
            reply.setAuthorName(user.getName());
        }
        apCommentRepayMapper.insert(reply);
        // 刷新主评论回复数
        apCommentMapper.updateReplyCount(reply.getCommentId());
        //消息通知：被回复人收到「xxx 回复了你的评论」
        notifyCommentReply(reply, user);
        return ResponseResult.okResult(null);
    }

    /** 查询某条评论的回复列表（APP-F13），commentId 支持加密串或明文数字 */
    @GetMapping("/reply/list")
    public ResponseResult replyList(@RequestParam(value = "comment_id", required = false) String commentId,
                                    @RequestParam(value = "commentId", required = false) String legacyCommentId) {
        Integer id = decryptId(firstNonBlank(commentId, legacyCommentId));
        if (id == null) {
            return ResponseResult.errorResult(500, "评论ID不能为空");
        }
        return ResponseResult.okResult(apCommentRepayMapper.selectByCommentId(id));
    }

    /**
     * 评论文章后通知作者；失败不影响评论主流程
     */
    private void notifyArticleComment(ApComment comment, ApUser user) {
        if (user == null || comment.getEntryId() == null) {
            return;
        }
        try {
            ApArticle article = apArticleMapper.selectById(comment.getEntryId().longValue());
            if (article == null || article.getAuthorId() == null) {
                return;
            }
            ApAuthor author = apAuthorMapper.selectById(article.getAuthorId().intValue());
            if (author == null || author.getUserId() == null || author.getUserId().equals(user.getId())) {
                return;
            }
            innerMessageClient.save(author.getUserId(), user.getId().intValue(),
                    MessageType.COMMENT_NOTICE, null);
        } catch (Exception e) {
            log.warn("notify article comment failed entryId={} userId={}", comment.getEntryId(), user.getId(), e);
        }
    }

    /**
     * 回复评论后通知被回复人；失败不影响回复主流程
     */
    private void notifyCommentReply(ApCommentRepay reply, ApUser user) {
        if (user == null || reply.getCommentId() == null) {
            return;
        }
        try {
            ApComment comment = apCommentMapper.selectById(reply.getCommentId());
            if (comment == null || comment.getAuthorId() == null
                    || comment.getAuthorId().equals(user.getId())) {
                return;
            }
            String content = StringUtils.isNotBlank(user.getName())
                    ? user.getName() + " 回复了你的评论" : "有人回复了你的评论";
            innerMessageClient.save(comment.getAuthorId().longValue(), user.getId().intValue(),
                    MessageType.COMMENT_NOTICE, content);
        } catch (Exception e) {
            log.warn("notify comment reply failed commentId={} userId={}", reply.getCommentId(), user.getId(), e);
        }
    }

    private String firstNonBlank(String a, String b) {
        if (a != null && !a.trim().isEmpty()) {
            return a.trim();
        }
        return b == null ? null : b.trim();
    }

    /** query 参数按 IdEncrypt 契约解析：优先解密，失败回退明文数字 */
    private Integer decryptId(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return IdsUtils.decryptInt(value);
        } catch (Exception e) {
            try {
                return Integer.valueOf(value);
            } catch (NumberFormatException ex) {
                return null;
            }
        }
    }
}
