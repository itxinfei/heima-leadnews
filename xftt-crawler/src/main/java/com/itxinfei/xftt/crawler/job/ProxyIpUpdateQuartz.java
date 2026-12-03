package com.itxinfei.xftt.crawler.job;

import com.itxinfei.xftt.common.quartz.AbstractJob;
import com.itxinfei.xftt.crawler.proxy.ProxyIpManager;
import com.itxinfei.xftt.model.crawler.core.proxy.CrawlerProxyProvider;
import lombok.extern.log4j.Log4j2;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@DisallowConcurrentExecution
@Log4j2
public class ProxyIpUpdateQuartz extends AbstractJob {
    @Override
    public String[] triggerCron() {
        //单次执行要抓 50 个代理并逐个校验(每个 5s)，耗时 250s+；
        //原 cron 为每 1 分钟，触发周期远小于执行时长，@DisallowConcurrentExecution 会把后续触发全挡成 BLOCKED。
        //按 10 分钟一次，与 proxyIpValidate 对齐。详见《中间件部署方案》§11.31。
        return new String[]{"0 0/10 * * * ?"};
    }

    @Autowired
    private ProxyIpManager proxyIpManager;

    @Autowired
    private CrawlerProxyProvider crawlerProxyProvider;

    @Override
    protected void executeInternal(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        long currentTimeMillis = System.currentTimeMillis();
        log.info("开始更新代理ip");
        proxyIpManager.updateProxyIp();
        crawlerProxyProvider.updateProxy();
        log.info("更新代理ip完成，耗时:{}",System.currentTimeMillis()-currentTimeMillis);
    }
}
