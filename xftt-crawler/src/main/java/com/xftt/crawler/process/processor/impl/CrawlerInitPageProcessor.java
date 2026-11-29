package com.xftt.crawler.process.processor.impl;

import com.xftt.crawler.process.entity.CrawlerConfigProperty;
import com.xftt.crawler.process.processor.AbstractCrawlerPageProcessor;
import com.xftt.model.crawler.enums.CrawlerEnum;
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
        //导航页抽取结果直接决定后续 HELP/正文页能否入队，数量异常时必须能从日志一眼看出
        log.info("初始化页面抽取HELP链接数量：{}，xpath:{}，url:{}", helpUrl.size(), initXpath, page.getUrl());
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
