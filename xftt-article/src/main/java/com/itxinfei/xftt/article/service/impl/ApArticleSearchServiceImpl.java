package com.itxinfei.xftt.article.service.impl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.itxinfei.xftt.article.service.ApArticleSearchService;
import com.itxinfei.xftt.article.utils.Trie;
import com.itxinfei.xftt.common.common.contants.Contants;
import com.itxinfei.xftt.common.common.contants.ESIndexConstants;
import com.itxinfei.xftt.common.common.pojo.EsIndexEntity;
import com.itxinfei.xftt.model.article.dtos.UserSearchDto;
import com.itxinfei.xftt.model.article.pojos.ApArticle;
import com.itxinfei.xftt.model.article.pojos.ApArticleConfig;
import com.itxinfei.xftt.model.article.pojos.ApArticleContent;
import com.itxinfei.xftt.model.article.pojos.ApAssociateWords;
import com.itxinfei.xftt.model.article.pojos.ApHotWords;
import com.itxinfei.xftt.model.behavior.pojos.ApBehaviorEntry;
import com.itxinfei.xftt.model.common.dtos.ResponseResult;
import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;
import com.itxinfei.xftt.model.mappers.app.ApArticleMapper;
import com.itxinfei.xftt.model.mappers.app.ApArticleConfigMapper;
import com.itxinfei.xftt.model.mappers.app.ApArticleContentMapper;
import com.itxinfei.xftt.model.mappers.app.ApAssociateWordsMapper;
import com.itxinfei.xftt.model.mappers.app.ApBehaviorEntryMapper;
import com.itxinfei.xftt.model.mappers.app.ApHotWordsMapper;
import com.itxinfei.xftt.model.mappers.app.ApUserSearchMapper;
import com.itxinfei.xftt.model.user.pojos.ApUser;
import com.itxinfei.xftt.model.user.pojos.ApUserSearch;
import com.itxinfei.xftt.utils.threadlocal.AppThreadLocalUtils;
import com.itxinfei.xftt.model.crawler.core.parse.ZipUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@SuppressWarnings("all")
@Log4j2
public class ApArticleSearchServiceImpl implements ApArticleSearchService {

    @Autowired
    private ApBehaviorEntryMapper apBehaviorEntryMapper;

    public ResponseResult getEntryId(UserSearchDto dto) {
        ApUser user = AppThreadLocalUtils.getUser();
        if (user == null && dto.getEquipmentId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_REQUIRE);
        }
        Long userId = null;
        if (user != null) {
            userId = user.getId();
        }
        ApBehaviorEntry apBehaviorEntry = apBehaviorEntryMapper.selectByUserIdOrEquipemntId(userId, dto.getEquipmentId());
        if (apBehaviorEntry == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }
        return ResponseResult.okResult(apBehaviorEntry.getId());
    }

    @Autowired
    private ApUserSearchMapper apUserSearchMapper;

    @Override
    public ResponseResult findUserSearch(UserSearchDto dto) {
        if (dto.getPageSize() > 50 || dto.getPageSize() < 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }
        ResponseResult result = getEntryId(dto);
        if (result.getCode() != AppHttpCodeEnum.SUCCESS.getCode()) {
            return result;
        }
        List<ApUserSearch> list = apUserSearchMapper.selectByEntryId((int) result.getData(), dto.getPageSize());
        return ResponseResult.okResult(list);
    }

    @Override
    public ResponseResult delUserSearch(UserSearchDto dto) {
        if (dto.getHisList() == null || dto.getHisList().size() <= 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_REQUIRE);
        }
        ResponseResult result = getEntryId(dto);
        if (result.getCode() != AppHttpCodeEnum.SUCCESS.getCode()) {
            return result;
        }
        List<Integer> ids = dto.getHisList().stream().map(ApUserSearch::getId).collect(Collectors.toList());
        int count = apUserSearchMapper.delUserSearch((int) result.getData(), ids);
        return ResponseResult.okResult(count);
    }

    @Override
    public ResponseResult clearUserSearch(UserSearchDto dto) {
        ResponseResult result = getEntryId(dto);
        if (result.getCode() != AppHttpCodeEnum.SUCCESS.getCode()) {
            return result;
        }
        int count = apUserSearchMapper.clearUserSearch((int) result.getData());
        return ResponseResult.okResult(count);
    }

    @Autowired
    private ApHotWordsMapper apHotWordsMapper;

    @Override
    public ResponseResult hotkeywords(String date) {
        if (StringUtils.isEmpty(date)) {
            date = DateFormatUtils.format(new Date(), "yyyy-MM-dd");
        }
        List<ApHotWords> apHotWords = apHotWordsMapper.queryByHotDate(date);
        return ResponseResult.okResult(apHotWords);
    }

    @Autowired
    private ApAssociateWordsMapper apAssociateWordsMapper;

    @Override
    public ResponseResult searchAssociate(UserSearchDto dto) {
        if (dto.getPageSize() > 50 || dto.getPageSize() < 1) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }
        List<ApAssociateWords> apAssociateWords = apAssociateWordsMapper
                .selectByAssociateWords("%" + dto.getSearchWords() + "%", dto.getPageSize());
        return ResponseResult.okResult(apAssociateWords);
    }

    @Override
    public ResponseResult saveUserSearch(Integer entryId, String searchWords) {
        int count = apUserSearchMapper.checkExist(entryId, searchWords);
        if (count > 0) {
            return ResponseResult.okResult(1);
        }
        ApUserSearch apUserSearch = new ApUserSearch();
        apUserSearch.setEntryId(entryId);
        apUserSearch.setKeyword(searchWords);
        apUserSearch.setStatus(1);
        apUserSearch.setCreatedTime(new Date());
        int insert = apUserSearchMapper.insert(apUserSearch);
        return ResponseResult.okResult(insert);
    }

    @Autowired
    private ElasticsearchClient elasticsearchClient;

    @Autowired
    private ApArticleMapper apArticleMapper;

    @Autowired
    private ApArticleContentMapper apArticleContentMapper;

    @Autowired
    private ApArticleConfigMapper apArticleConfigMapper;

    @Override
    public ResponseResult esArticleSearch(UserSearchDto dto) {
        if (dto.getFromIndex() == 0) {
            ResponseResult ret = getEntryId(dto);
            if (ret.getCode() != AppHttpCodeEnum.SUCCESS.getCode()) {
                return ret;
            }
            saveUserSearch((int) ret.getData(), dto.getSearchWords());
        }
        try {
            SearchResponse<ApArticle> searchResult = elasticsearchClient.search(s -> s
                            .index(ESIndexConstants.ARTICLE_INDEX)
                            .from(dto.getFromIndex())
                            .size(dto.getPageSize())
                            .query(q -> q.multiMatch(mm -> mm.fields("title", "content").query(dto.getSearchWords()))),
                    ApArticle.class);
            List<ApArticle> resultList = new ArrayList<>();
            for (Hit<ApArticle> hit : searchResult.hits().hits()) {
                ApArticle source = hit.source();
                if (source == null || source.getId() == null) {
                    continue;
                }
                ApArticle apArticle = apArticleMapper.selectById(Long.valueOf(source.getId()));
                if (apArticle != null) {
                    resultList.add(apArticle);
                }
            }
            return ResponseResult.okResult(resultList);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
    }

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public ResponseResult searchAssocicationV2(UserSearchDto dto) {
        if (dto == null || dto.getPageSize() > 50) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }
        String assoStr = redisTemplate.opsForValue().get("associte_list");
        List<ApAssociateWords> aw;
        if (StringUtils.isNotEmpty(assoStr)) {
            aw = Contants.objectMapper.readValue(assoStr, new TypeReference<List<ApAssociateWords>>() {
            });
        } else {
            aw = apAssociateWordsMapper.selectAllAssociateWords();
            redisTemplate.opsForValue().set("associte_list", Contants.objectMapper.writeValueAsString(aw));
        }
        Trie t = new Trie();
        for (ApAssociateWords a : aw) {
            t.insert(a.getAssociateWords());
        }
        List<String> ret = t.startWith(dto.getSearchWords());
        List<ApAssociateWords> list = new ArrayList<>();
        for (String s : ret) {
            ApAssociateWords apAssociateWords = new ApAssociateWords();
            apAssociateWords.setAssociateWords(s);
            list.add(apAssociateWords);
        }
        return ResponseResult.okResult(list);
    }

    @Override
    public ResponseResult backfillIndex(Long lastId) {
        long cursor = (lastId == null ? 0L : lastId);
        int total = 0;
        int skipped = 0;
        try {
            // 索引缺失时自动创建；使用 ES 内置 standard 分词（共享栈未安装 IK 插件，避免依赖外部插件）
            boolean exists = elasticsearchClient.indices().exists(e -> e.index(ESIndexConstants.ARTICLE_INDEX)).value();
            if (!exists) {
                elasticsearchClient.indices().create(c -> c
                        .index(ESIndexConstants.ARTICLE_INDEX)
                        .mappings(m -> m
                                .properties("title", p -> p.text(t -> t.analyzer("standard")))
                                .properties("content", p -> p.text(t -> t.analyzer("standard")))));
            }
            while (true) {
                List<ApArticle> batch = apArticleMapper.selectBackfillBatch(cursor, 500);
                if (batch == null || batch.isEmpty()) {
                    break;
                }
                List<EsIndexEntity> entities = buildBackfillEntities(batch);
                skipped += (batch.size() - entities.size());
                if (!entities.isEmpty()) {
                    BulkRequest.Builder br = new BulkRequest.Builder();
                    for (EsIndexEntity entity : entities) {
                        br.operations(op -> op.index(idx -> idx
                                .index(ESIndexConstants.ARTICLE_INDEX)
                                .id(String.valueOf(entity.getId()))
                                .document(entity)));
                    }
                    BulkResponse bulkResponse = elasticsearchClient.bulk(br.build());
                    if (bulkResponse.errors()) {
                        log.error("ES 回填 bulk 存在失败项，游标 lastId={}", cursor);
                    }
                }
                total += entities.size();
                cursor = batch.get(batch.size() - 1).getId().longValue();
                log.info("ES 回填进度：已写入 {} 篇，跳过删/下架 {} 篇，游标 lastId={}", total, skipped, cursor);
            }
            Map<String, Object> result = new HashMap<>();
            result.put("total", total);
            result.put("lastId", cursor);
            result.put("skipped", skipped);
            return ResponseResult.okResult(result);
        } catch (Exception e) {
            log.error("ES 索引回填异常，游标 lastId={}", cursor, e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SERVER_ERROR);
        }
    }

    /**
     * 将一批 ap_article 组装为 ES 文档：批量查正文并 gunzip 解压，关联 config 过滤已删除/下架。
     */
    private List<EsIndexEntity> buildBackfillEntities(List<ApArticle> batch) {
        List<EsIndexEntity> entities = new ArrayList<>();
        if (batch == null || batch.isEmpty()) {
            return entities;
        }
        List<String> articleIds = batch.stream().map(a -> String.valueOf(a.getId())).collect(Collectors.toList());
        // 批量查正文并解压
        Map<String, String> contentMap = new HashMap<>();
        List<ApArticleContent> contents = apArticleContentMapper.selectByArticleIds(articleIds);
        if (contents != null) {
            for (ApArticleContent c : contents) {
                if (c.getArticleId() != null) {
                    contentMap.put(String.valueOf(c.getArticleId()), ZipUtils.gunzip(c.getContent()));
                }
            }
        }
        // 批量查配置，用于过滤已删除/下架
        Map<String, ApArticleConfig> configMap = new HashMap<>();
        List<ApArticleConfig> configs = apArticleConfigMapper.selectByArticleIds(articleIds);
        if (configs != null) {
            for (ApArticleConfig cfg : configs) {
                if (cfg.getArticleId() != null) {
                    configMap.put(String.valueOf(cfg.getArticleId()), cfg);
                }
            }
        }
        for (ApArticle article : batch) {
            String idStr = String.valueOf(article.getId());
            ApArticleConfig cfg = configMap.get(idStr);
            if (cfg != null && (Boolean.TRUE.equals(cfg.getIsDelete()) || Boolean.TRUE.equals(cfg.getIsDown()))) {
                continue; // 跳过已删除/下架
            }
            EsIndexEntity entity = new EsIndexEntity();
            entity.setId(article.getId().longValue());
            entity.setTitle(article.getTitle());
            entity.setContent(contentMap.get(idStr));
            entity.setChannelId(article.getChannelId() == null ? null : article.getChannelId().longValue());
            entity.setPublishTime(article.getPublishTime());
            entity.setStatus(1L);
            entity.setUserId(article.getAuthorId());
            entities.add(entity);
        }
        return entities;
    }
}
