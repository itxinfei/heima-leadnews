package com.itxinfei.xftt.model.crawler.core.callback;


import com.itxinfei.xftt.model.crawler.core.cookie.CrawlerCookie;

public interface CookieCallBack {
    /**
     * 获取CookieMap
     *
     * @return
     */
    public CrawlerCookie getCookieEntity(String url);


}
