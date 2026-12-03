package com.itxinfei.xftt.crawler.process.processor.impl;

import com.itxinfei.xftt.crawler.helper.CrawlerHelper;
import com.itxinfei.xftt.crawler.process.entity.CrawlerConfigProperty;
import com.itxinfei.xftt.crawler.process.processor.AbstractCrawlerPageProcessor;
import com.itxinfei.xftt.model.crawler.enums.CrawlerEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import us.codecraft.webmagic.Page;
import us.codecraft.webmagic.selector.Html;

import java.util.ArrayList;
import java.util.List;

@Component
@Log4j2
public class CrawlerHelpPageProcessor extends AbstractCrawlerPageProcessor {

    @Autowired
    private CrawlerConfigProperty crawlerConfigProperty;

    @Autowired
    private CrawlerHelper crawlerHelper;

    /**
     * 处理数据
     * @param page
     */
    @Override
    public void handelPage(Page page) {
        //获取类型
        String handelType = crawlerHelper.getHandelType(page.getRequest());
        long currentTime = System.currentTimeMillis();
        String requestUrl = page.getUrl().get();
        log.info("开始解析帮助页，url:{},handelType:{}",requestUrl,handelType);
        //获取配置的抓取规则
        String helpCrawlerXpath = crawlerConfigProperty.getHelpCrawlerXpath();
        Integer crawlerHelpNextPagingSize = crawlerConfigProperty.getCrawlerHelpNextPagingSize();
        List<String> helpUrlList = page.getHtml().xpath(helpCrawlerXpath).links().all();
        if(null!=crawlerHelpNextPagingSize&&crawlerHelpNextPagingSize>1){
            //分页逻辑处理
            List<String> docPageUrlList = getDocPageUrlList(requestUrl,crawlerHelpNextPagingSize);
            if(null!=docPageUrlList && !docPageUrlList.isEmpty()){
                helpUrlList.addAll(docPageUrlList);
            }
        }
        //帮助页抽取结果决定正文页能否入队；抽 0 时同样要能区分“页面降级/风控”与“结构变更”
        String html = page.getHtml() == null ? null : page.getHtml().toString();
        int htmlLen = html == null ? 0 : html.length();
        boolean hasDetailLink = html != null && html.contains("/article/details/");
        boolean wafMark = html != null && (html.contains("acw_sc__v2") || html.contains("document.location.reload()"));
        String title = page.getHtml() == null ? "null" : page.getHtml().xpath("//title/text()").toString();
        log.info("帮助页抽取正文链接数量：{}，html长度：{}，detailLink：{}，waf标记：{}，title:{}，url:{}",
                helpUrlList.size(), htmlLen, hasDetailLink, wafMark, title, requestUrl);
        if (!helpUrlList.isEmpty()) {
            log.info("帮助页抽取样例：{}", helpUrlList.subList(0, Math.min(3, helpUrlList.size())));
        }
        addSpiderRequest(helpUrlList,page.getRequest(),CrawlerEnum.DocumentType.PAGE);
        log.info("解析帮助页数据完成，url:{},handelType:{},耗时:{}",page.getUrl(),handelType,System.currentTimeMillis()-currentTime);

    }

    private final String helpUrlSuffix = "?utm_source=feed";

    private final String helpPageSuffix = "/article/list/";

    /**
     * 获取分页后的数据
     * @param url
     * @param pageSize
     * @return
     */
    private List<String> getDocPageUrlList(String url, Integer pageSize) {
        List<String> docPagePaingUrlList = null;
        String pagingBase = getHelpPagingBase(url);
        if(null!=pagingBase){
            //分页的url
            List<String> pagePagingUrlList = generateHelpPagingUrl(pagingBase,pageSize);
            //获取分页数据中的目标url
            docPagePaingUrlList = getHelpPagingDocUrl(pagePagingUrlList);
        }
        return docPagePaingUrlList;
    }

    /**
     * 计算作者文章列表的分页地址前缀
     * <p>
     * 现版 INIT 抽到的是裸作者页（blog.csdn.net/<author>，没有 utm_source 参数），
     * 旧判据 url.endsWith("?utm_source=feed") 永远不会命中，导致 crawler.help.nextPagingSize
     * 配了也不生效（帮助页向来只拿首屏少量链接）。这里对两种形态都给出分页前缀，
     * 非作者页形态返回 null，保持不分页。
     *
     * @param url 帮助页url
     * @return 分页前缀（形如 https://blog.csdn.net/<author>/article/list/），无法识别时返回 null
     */
    private String getHelpPagingBase(String url) {
        if(url.endsWith(helpUrlSuffix)){
            return url.replace(helpUrlSuffix,helpPageSuffix);
        }
        //去 query 后判断路径是否只有一段
        String noQuery = url.contains("?") ? url.substring(0, url.indexOf('?')) : url;
        int schemeEnd = noQuery.indexOf("//");
        int pathStart = noQuery.indexOf('/', schemeEnd >= 0 ? schemeEnd + 2 : 0);
        boolean singlePath = pathStart < 0 || noQuery.indexOf('/', pathStart + 1) < 0;
        return singlePath ? noQuery + helpPageSuffix : null;
    }

    /**
     * 获取分页后的url(文章的url列表)
     * @param pagePagingUrlList
     * @return
     */
    private List<String> getHelpPagingDocUrl(List<String> pagePagingUrlList) {
        long currentTimeMillis = System.currentTimeMillis();
        log.info("开始进行分页抓取doc页面");
        List<String> docUrlList = new ArrayList<>();
        int failCount=0;
        if(!pagePagingUrlList.isEmpty()){
            for (String url : pagePagingUrlList) {
                log.info("开始进行help页面分页处理，url:{}",url);
                String htmlData = getOriginalRequestHtmlData(url, null);
                boolean validate = crawlerHelper.getDataValidateCallBack().validate(htmlData);
                if(validate){
                    List<String> urlList = new Html(htmlData).xpath(crawlerConfigProperty.getHelpCrawlerXpath()).links().all();
                    if(!urlList.isEmpty()){
                        docUrlList.addAll(urlList);
                    }else {
                        failCount++;
                        if(failCount>2){
                            break;
                        }
                    }
                }
            }
        }
        log.info("分页抓取doc页面完成，耗时:{}",System.currentTimeMillis()-currentTimeMillis);
        return docUrlList;
    }

    /**
     * 生成分页的url
     * @param url
     * @param pageSize
     * @return
     */
    private List<String> generateHelpPagingUrl(String pageUrl, Integer pageSize) {
        //pageUrl 已是分页前缀（见 getHelpPagingBase），直接拼页码
        List<String> pagePagingUrlList = new ArrayList<>();
        for(int i = 2;i<pageSize;i++){
            pagePagingUrlList.add(pageUrl+i);
        }
        return pagePagingUrlList;
    }

    /**
     * 处理的爬虫类型
     * 正向
     * @param handelType
     * @return
     */
    @Override
    public boolean isNeedHandelType(String handelType) {
        return CrawlerEnum.HandelType.FORWARD.name().equals(handelType);
    }

    /**
     * 处理的文档类型
     * @param documentType
     * @return
     */
    @Override
    public boolean isNeedDocumentType(String documentType) {
        return CrawlerEnum.DocumentType.HELP.name().equals(documentType);
    }

    /**
     * 优先级
     * @return
     */
    @Override
    public int getPriority() {
        return 110;
    }
}
