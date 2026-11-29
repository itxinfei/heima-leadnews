package com.xftt.crawler.helper;

import com.alibaba.fastjson.JSONObject;
import com.xftt.model.crawler.core.callback.DataValidateCallBack;
import com.xftt.model.crawler.core.cookie.CrawlerCookie;
import com.xftt.model.crawler.core.cookie.CrawlerHtml;
import com.xftt.model.crawler.core.parse.ParseItem;
import com.xftt.model.crawler.core.parse.impl.CrawlerParseItem;
import com.xftt.model.crawler.enums.CrawlerEnum;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import us.codecraft.webmagic.Page;
import us.codecraft.webmagic.Request;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 抓取辅助类
 */
@Log4j2
public class CrawlerHelper {

    /**
     * 抓取保存请求数据的主键
     */
    private final String CRAWLER_PROCESS_FLOW_DATA = "CRAWLER_PROCESS_FLOW_DATA";

    /**
     * 数据转换主键
     */
    private final String CRAWLER_PROCESS_PARSE_ITEM_DATA = "CRAWLER_PROCESS_PARSE_ITEM_DATA";

    /**
     * 数据校验辅助类
     */
    private DataValidateCallBack dataValidateCallBack;

    public DataValidateCallBack getDataValidateCallBack() {
        return dataValidateCallBack;
    }

    public void setDataValidateCallBack(DataValidateCallBack dataValidateCallBack) {
        this.dataValidateCallBack = dataValidateCallBack;
    }


    /**
     * 获取 ParseItem
     *
     * @param request
     * @return
     */
    public ParseItem getParseItem(Request request) {
        ParseItem parseItem = null;
        if (null != request) {
            Object parseItemObject = request.getExtra(CRAWLER_PROCESS_PARSE_ITEM_DATA);
            if (parseItemObject instanceof JSONObject) {
                parseItem = ((JSONObject) parseItemObject).toJavaObject(CrawlerParseItem.class);
            } else if (parseItemObject instanceof ParseItem) {
                parseItem = (ParseItem) parseItemObject;
            }
        }
        return parseItem;
    }


    /**
     * 设置
     *
     * @return
     */
    public void setParseItem(Request request, ParseItem parseItem) {
        if (null != request && null != parseItem) {
            Map<String, Object> extraMap = request.getExtras();
            if (null == extraMap) {
                extraMap = new HashMap<String, Object>();
                request.setExtras(extraMap);
            }
            if (!extraMap.containsKey(CRAWLER_PROCESS_PARSE_ITEM_DATA)) {
                extraMap.put(CRAWLER_PROCESS_PARSE_ITEM_DATA, parseItem);
            }
        }
    }


    /**
     * 获取操作的处理类型
     *
     * @param request
     * @return
     */
    public String getHandelType(Request request) {
        String handelType = CrawlerEnum.HandelType.FORWARD.name();
        ParseItem parseItem = getParseItem(request);
        if (null != parseItem) {
            handelType = parseItem.getHandelType();
        }
        return handelType;
    }


    /**
     * 获取操作的文档类型
     *
     * @param request
     * @return
     */
    public String getDocumentType(Request request) {
        String documentType = CrawlerEnum.DocumentType.OTHER.name();
        ParseItem parseItem = getParseItem(request);
        if (null != parseItem) {
            documentType = parseItem.getDocumentType();
        }
        return documentType;
    }


    /**
     * 请求校验
     *
     * @param page
     * @return
     */
    public boolean requestValidation(Page page) {
        long currentTime = System.currentTimeMillis();
        log.info("开始校验下载数据，url:{}", page.getUrl());
        boolean flag = false;
        DataValidateCallBack dataValidateCallBack = getDataValidateCallBack();
        if (null != dataValidateCallBack) {
            flag = dataValidateCallBack.validate(page.getHtml().toString());
            log.info("校验数据状态：flag:{}", flag);
        }
        log.info("校验下载数据完成，url:{}，状态：{},耗时：{}", page.getUrl(), flag, System.currentTimeMillis() - currentTime);
        return flag;
    }


    /**
     * 请求校验
     *
     * @param crawlerHtml
     * @return
     */
    public boolean requestValidation(CrawlerHtml crawlerHtml) {
        boolean flag = false;
        long currentTime = System.currentTimeMillis();
        log.info("开始校验下载数据，url:{}", crawlerHtml.getUrl());
        if (null != crawlerHtml && StringUtils.isNotEmpty(crawlerHtml.getHtml())) {
            //反爬降级页会写机器人会话/验证码挑战cookie（bc_bot_session / waf_captcha_*），
            //这类页面正文是空壳、不含acw_sc__v2+reload，只看html会误判成功（表现为“下载成功但抽取0条”）。
            if (isRiskControlCookie(crawlerHtml.getCrawlerCookieList())) {
                log.warn("命中反爬降级特征(cookie)，url:{}", crawlerHtml.getUrl());
            } else {
                DataValidateCallBack dataValidateCallBack = getDataValidateCallBack();
                if (null != dataValidateCallBack) {
                    flag = dataValidateCallBack.validate(crawlerHtml.getHtml().toString());
                    log.info("校验数据状态：flag:{}", flag);
                }
            }
        }
        log.info("校验下载数据完成，url:{}，状态：{},耗时：{}", crawlerHtml.getUrl(), flag, System.currentTimeMillis() - currentTime);
        return flag;
    }

    /**
     * CSDN 反爬降级特征cookie：机器人会话 bc_bot_session、验证码挑战 waf_captcha_*
     * （正常访问只有设备指纹 bc_bot_fp 与统计类cookie，不会触发）
     *
     * @param crawlerCookieList
     * @return true 疑似被反爬降级
     */
    private boolean isRiskControlCookie(List<CrawlerCookie> crawlerCookieList) {
        if (null == crawlerCookieList || crawlerCookieList.isEmpty()) {
            return false;
        }
        for (CrawlerCookie crawlerCookie : crawlerCookieList) {
            if (null == crawlerCookie || StringUtils.isEmpty(crawlerCookie.getName())) {
                continue;
            }
            String name = crawlerCookie.getName();
            if ("bc_bot_session".equals(name) || name.startsWith("waf_captcha")) {
                return true;
            }
        }
        return false;
    }

}
