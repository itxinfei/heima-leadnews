package com.itxinfei.xftt.crawler.process.scheduler;

import com.alibaba.fastjson.JSON;
import com.itxinfei.xftt.crawler.helper.CrawlerHelper;
import com.itxinfei.xftt.crawler.process.ProcessFlow;
import com.itxinfei.xftt.crawler.process.entity.ProcessFlowData;
import com.itxinfei.xftt.crawler.service.CrawlerNewsAdditionalService;
import com.itxinfei.xftt.model.crawler.enums.CrawlerEnum;

import lombok.extern.log4j.Log4j2;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import us.codecraft.webmagic.Request;
import us.codecraft.webmagic.Task;
import us.codecraft.webmagic.scheduler.RedisScheduler;

@Log4j2
public class DbAndRedisScheduler extends RedisScheduler implements ProcessFlow {

    @Autowired
    private CrawlerNewsAdditionalService crawlerNewsAdditionalService;

    @Autowired
    private CrawlerHelper crawlerHelper;

    public DbAndRedisScheduler(String host){
        super(host);
    }

    public DbAndRedisScheduler(JedisPool pool){
        super(pool);
    }

    /**
     * 高优先级请求：导航页(INIT)与作者页(HELP)是整条采集链路的入口，必须先于详情页消费。
     * <p>
     * 背景：父类 {@code pushWhenNoDuplicate} 固定 {@code rpush}、{@code poll} 固定 {@code lpop}，队列纯 FIFO。
     * 详情页量被分页放大后（单作者几十条），入口请求永远排在队尾形成饥饿——新作者断供，
     * 采集退化为只消费存量详情页。这里仅让入口请求走 {@code lpush} 队首，队列仍是 list，
     * 不引入第二套结构。
     */
    private boolean isHighPriority(Request request) {
        String documentType = crawlerHelper.getDocumentType(request);
        return CrawlerEnum.DocumentType.INIT.name().equals(documentType)
                || CrawlerEnum.DocumentType.HELP.name().equals(documentType);
    }

    @Override
    protected void pushWhenNoDuplicate(Request request, Task task) {
        Jedis jedis = pool.getResource();
        try {
            if (isHighPriority(request)) {
                jedis.lpush(getQueueKey(task), new String[]{request.getUrl()});
            } else {
                jedis.rpush(getQueueKey(task), new String[]{request.getUrl()});
            }
            if (request.getExtras() != null) {
                //item 表存的是 Request 序列化结果，poll 时靠它还原，与入队方向无关，逻辑与父类保持一致
                jedis.hset("item_" + task.getUUID(), DigestUtils.shaHex(request.getUrl()), JSON.toJSONString(request));
            }
        } finally {
            pool.returnResource(jedis);
        }
    }

    @Override
    public boolean isDuplicate(Request request, Task task) {
        String handelType = crawlerHelper.getHandelType(request);
        boolean isExist=false;
        //只有正向爬取的时候才会排重
        if(CrawlerEnum.HandelType.FORWARD.name().equals(handelType)){
            log.info("url排重开始，url:{},handelType:{}",request.getUrl(),handelType);
            //redis排重
            isExist = super.isDuplicate(request,task);
            //数据库进行排重
            if(!isExist){
                isExist = crawlerNewsAdditionalService.isExistUrl(request.getUrl());
            }
            log.info("url排重结束，url:{},handelType:{},isExist:{}",request.getUrl(),handelType,isExist);
        }else{
            log.info("反向爬取，不进行url排重");
        }
        return isExist;
    }

    @Override
    public void handel(ProcessFlowData processFlowData) {

    }

    @Override
    public CrawlerEnum.ComponentType getComponentType() {
        return CrawlerEnum.ComponentType.SCHEDULER;
    }

    @Override
    public int getPriority() {
        return 123;
    }
}
