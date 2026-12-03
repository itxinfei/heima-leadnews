package com.itxinfei.xftt.crawler.process.processor.impl;

import com.itxinfei.xftt.crawler.process.entity.CrawlerConfigProperty;
import com.itxinfei.xftt.crawler.process.processor.AbstractCrawlerPageProcessor;
import com.itxinfei.xftt.model.crawler.enums.CrawlerEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import us.codecraft.webmagic.Page;

import java.util.List;

@Component
@Log4j2
public class CrawlerInitPageProcessor extends AbstractCrawlerPageProcessor {

    @Autowired
    private CrawlerConfigProperty crawlerConfigProperty;

    @Override
    public void handelPage(Page page) {
        String initXpath = crawlerConfigProperty.getInitCrawlerXpath();
        List<String> helpUrl = page.getHtml().xpath(initXpath).links().all();
        //导航页抽取结果直接决定后续 HELP/正文页能否入队；抽 0 时必须能区分“页面被降级/风控”
        //与“页面结构变更”，否则只有一个 0 无法归因（2026-11-29 22:52 曾抽 0 且无任何现场信息）
        String html = page.getHtml() == null ? null : page.getHtml().toString();
        int htmlLen = html == null ? 0 : html.length();
        boolean hasItemBox = html != null && html.contains("article-item-box");
        boolean wafMark = html != null && (html.contains("acw_sc__v2") || html.contains("document.location.reload()"));
        String title = page.getHtml() == null ? "null" : page.getHtml().xpath("//title/text()").toString();
        log.info("初始化页面抽取HELP链接数量：{}，html长度：{}，itemBox：{}，waf标记：{}，title：{}，xpath:{}，url:{}",
                helpUrl.size(), htmlLen, hasItemBox, wafMark, title, initXpath, page.getUrl());
        if (!helpUrl.isEmpty()) {
            log.info("初始化页面抽取样例：{}", helpUrl.subList(0, Math.min(3, helpUrl.size())));
        }
        addSpiderRequest(helpUrl,page.getRequest(), CrawlerEnum.DocumentType.HELP);
    }

    @Override
    public boolean isNeedHandelType(String handelType) {
        return CrawlerEnum.HandelType.FORWARD.name().equals(handelType);
    }

    @Override
    public boolean isNeedDocumentType(String documentType) {
        return CrawlerEnum.DocumentType.INIT.name().equals(documentType);
    }

    @Override
    public int getPriority() {
        return 100;
    }
}
