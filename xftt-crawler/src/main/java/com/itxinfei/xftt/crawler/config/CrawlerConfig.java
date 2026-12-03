package com.itxinfei.xftt.crawler.config;

import com.itxinfei.xftt.crawler.helper.CookieHelper;
import com.itxinfei.xftt.crawler.helper.CrawlerHelper;
import com.itxinfei.xftt.crawler.process.entity.CrawlerConfigProperty;
import com.itxinfei.xftt.crawler.process.scheduler.DbAndRedisScheduler;
import com.itxinfei.xftt.crawler.service.CrawlerIpPoolService;
import com.itxinfei.xftt.crawler.utils.SeleniumClient;
import com.itxinfei.xftt.model.crawler.core.callback.DataValidateCallBack;
import com.itxinfei.xftt.model.crawler.core.callback.ProxyProviderCallBack;
import com.itxinfei.xftt.model.crawler.core.parse.ParseRule;
import com.itxinfei.xftt.model.crawler.core.proxy.CrawlerProxy;
import com.itxinfei.xftt.model.crawler.core.proxy.CrawlerProxyProvider;
import com.itxinfei.xftt.model.crawler.enums.CrawlerEnum;
import com.itxinfei.xftt.model.crawler.pojos.ClIpPool;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import redis.clients.jedis.JedisPool;
import us.codecraft.webmagic.Spider;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Configuration
@PropertySource("classpath:crawler.properties")
@ConfigurationProperties(prefix = "crawler.init.url")
public class CrawlerConfig {

    private String prefix;//https://www.csdn.net/nav/
    private String suffix;//java,web,arch,db,mobile,ops,sec

    @Value("${crux.cookie.name}")
    private String CRUX_COOKIE_NAME;

    public List<String> getInitCrawlerUrlList(){
        List<String> initCrawlerUrlList = new ArrayList<>();
        if(StringUtils.isNotEmpty(suffix)){
            String[] urlArray = suffix.split(",");
            if(urlArray!=null && urlArray.length>0){
                for(int i = 0;i<urlArray.length;i++){
                    String initUrl = urlArray[i];
                    if(StringUtils.isNotEmpty(initUrl)){
                        if(!initUrl.toLowerCase().startsWith("http")){
                            initCrawlerUrlList.add(prefix+initUrl);
                        }
                    }
                }
            }
        }
        return initCrawlerUrlList;
    }

    @Bean
    public SeleniumClient getSeleniumClient() {
        return new SeleniumClient();
    }

    /**
     * 设置Cookie辅助类
     *
     * @return
     */
    @Bean
    public CookieHelper getCookieHelper() {
        return new CookieHelper(CRUX_COOKIE_NAME);
    }

    /**
     * 数据校验匿名内部类
     * @param cookieHelper
     * @return
     */
    private DataValidateCallBack getDataValidateCallBack(CookieHelper cookieHelper) {
        return new DataValidateCallBack() {
            @Override
            public boolean validate(String content) {
                boolean flag = true;
                if (StringUtils.isEmpty(content)) {
                    flag = false;
                } else {
                    boolean isContains_acw_sc_v2 = content.contains("acw_sc__v2");
                    boolean isContains_location_reload = content.contains("document.location.reload()");
                    if (isContains_acw_sc_v2 && isContains_location_reload) {
                        flag = false;
                    }
                }
                return flag;
            }
        };
    }



    /**
     * CrawerHelper 辅助类
     *
     * @return
     */
    @Bean
    public CrawlerHelper getCrawerHelper() {
        CookieHelper cookieHelper = getCookieHelper();
        CrawlerHelper crawerHelper = new CrawlerHelper();
        DataValidateCallBack dataValidateCallBack = getDataValidateCallBack(cookieHelper);
        crawerHelper.setDataValidateCallBack(dataValidateCallBack);
        return crawerHelper;
    }

    @Value("${proxy.isUsedProxyIp}")
    private Boolean isUsedProxyIp;

    /**
     * CrawlerProxyProvider bean
     *
     * @return
     */
    @Bean
    public CrawlerProxyProvider getCrawlerProxyProvider() {
        CrawlerProxyProvider crawlerProxyProvider = new CrawlerProxyProvider();
        crawlerProxyProvider.setUsedProxyIp(isUsedProxyIp);
        //设置动态代理
        crawlerProxyProvider.setProxyProviderCallBack(new ProxyProviderCallBack() {
            @Override
            public List<CrawlerProxy> getProxyList() {
                return getCrawlerProxyList();
            }

            @Override
            public void unavilable(CrawlerProxy crawlerProxy) {
                unavilableProxy(crawlerProxy);
            }
        });
        return crawlerProxyProvider;
    }

    @Autowired
    private CrawlerIpPoolService crawlerIpPoolService;

    /**
     * 获取初始化的ip列表
     * @return
     */
    public List<CrawlerProxy> getCrawlerProxyList(){
        List<CrawlerProxy> crawlerProxyList = new ArrayList<>();
        ClIpPool clIpPool = new ClIpPool();
        clIpPool.setDuration(5);
        List<ClIpPool> clIpPools = crawlerIpPoolService.queryAvailabelList(clIpPool);
        if(null != clIpPools && !clIpPools.isEmpty()){
            for (ClIpPool ipPool : clIpPools) {
                crawlerProxyList.add(new CrawlerProxy(ipPool.getIp(),ipPool.getPort()));
            }
        }

        return crawlerProxyList;
    }

    /**
     * 代理ip不可用处理方法
     * @param crawlerProxy
     */
    public void unavilableProxy(CrawlerProxy crawlerProxy){
        if(crawlerProxy != null){
            crawlerIpPoolService.unAvailabelProxy(crawlerProxy,"自动禁用");
        }
    }


    // CSDN 导航页 2026 版结构：文章卡片 div.article-item-box，卡片内 a.user-info 是作者主页链接
    // （旧结构 ul.feedlist_mod 已下线，原 xpath 抽不到任何链接）
    private String initCrawlerXpath="//div[contains(@class,'article-item-box')]//a[contains(@class,'user-info')]";

    // 作者主页（blog.csdn.net/<author>）与导航页结构不同：没有 article-item-box/article-list 容器，
    // 但同样含 /article/details/ 链接。故只按 href 特征抽，不限容器；多余的推荐链接由详情页解析与 URL 排重兜底。
    private String helpCrawlerXpath="//a[contains(@href,'/article/details/')]";

    @Value("${crawler.help.nextPagingSize}")
    private Integer crawlerHelpNextPagingSize;

    @Bean
    public CrawlerConfigProperty getCrawlerConfigProperty(){
        CrawlerConfigProperty property = new CrawlerConfigProperty();
        //初始化url列表
        property.setInitCrawlerUrlList(getInitCrawlerUrlList());
        //初始化url解析规则定义
        property.setInitCrawlerXpath(initCrawlerXpath);
        //用户空间下的解析规则  url
        property.setHelpCrawlerXpath(helpCrawlerXpath);
        //抓取用户空间下的页大小
        property.setCrawlerHelpNextPagingSize(crawlerHelpNextPagingSize);
        //目标页的解析规则
        property.setTargetParseRuleList(getTargetParseRuleList());

        return property;
    }

    /**
     * 目标页的解析规则
     * @return
     */
    private List<ParseRule> getTargetParseRuleList() {
        List<ParseRule> parseRules = new ArrayList<ParseRule>(){{
            //标题
            add(new ParseRule("title", CrawlerEnum.ParseRuleType.XPATH,"//h1[@class='title-article']/text()"));
            //作者
            add(new ParseRule("author",CrawlerEnum.ParseRuleType.XPATH,"//a[@class='follow-nickName']/text()"));
            //发布日期
            add(new ParseRule("releaseDate",CrawlerEnum.ParseRuleType.XPATH,"//span[@class='time']/text()"));
            //标签
            add(new ParseRule("labels",CrawlerEnum.ParseRuleType.XPATH,"//span[@class='tags-box']/a/text()"));
            //个人空间
            add(new ParseRule("personalSpace",CrawlerEnum.ParseRuleType.XPATH,"//a[@class='follow-nickName']/@href"));
            //阅读量
            add(new ParseRule("readCount",CrawlerEnum.ParseRuleType.XPATH,"//span[@class='read-count']/text()"));
            //点赞量
            add(new ParseRule("likes",CrawlerEnum.ParseRuleType.XPATH,"//div[@class='tool-box']/ul[@class='meau-list']/li[@class='btn-like-box']/button/p/text()"));
            //回复次数
            add(new ParseRule("commentCount",CrawlerEnum.ParseRuleType.XPATH,"//div[@class='tool-box']/ul[@class='meau-list']/li[@class='to-commentBox']/a/p/text()"));
            //文章内容
            add(new ParseRule("content",CrawlerEnum.ParseRuleType.XPATH,"//div[@id='content_views']/html()"));
        }};
        return parseRules;
    }

    @Value("${redis.host}")
    private String redisHost;
    @Value("${redis.port}")
    private int reidsPort;
    @Value("${redis.timeout}")
    private int reidstimeout;
    @Value("${redis.password}")
    private String reidsPassword;

    @Bean
    public DbAndRedisScheduler getDbAndRedisScheduler() {
        GenericObjectPoolConfig genericObjectPoolConfig = new GenericObjectPoolConfig();
        // 密码必须用配置值：写死 null 时 Redis 开了 requirepass 会直接报 NOAUTH Authentication required.
        JedisPool jedisPool = new JedisPool(genericObjectPoolConfig, redisHost, reidsPort, reidstimeout, reidsPassword, 0);
        return new DbAndRedisScheduler(jedisPool);
    }

    private Spider spider;

    public Spider getSpider() {
        return spider;
    }

    public void setSpider(Spider spider) {
        this.spider = spider;
    }


}
