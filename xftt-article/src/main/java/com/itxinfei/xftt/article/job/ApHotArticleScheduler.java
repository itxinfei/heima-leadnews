package com.itxinfei.xftt.article.job;

import com.itxinfei.xftt.article.service.ApHotArticleService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 热文章分值定时计算。
 * <p>
 * 原实现走 Quartz（{@link AppHotArticleQuartz}），但本工程未启用 Quartz 调度
 * （QuartzAutoConfiguration 未生效、article 无 QRTZ_ 表，该 Job 从未被注册执行），
 * 因此统一改用 Spring 原生 {@link Scheduled}（article 已 @EnableScheduling）。
 * cron 与原触发器保持一致：每 5 分钟一次。
 */
@Component
@Log4j2
public class ApHotArticleScheduler {

    @Autowired
    private ApHotArticleService apHotArticleService;

    @Scheduled(cron = "0 0/5 * * * ?")
    public void computeHotArticle() {
        long start = System.currentTimeMillis();
        log.info("开始定时计算热文章分值");
        try {
            apHotArticleService.computeHotArticle();
        } catch (Exception e) {
            log.error("计算热文章分值失败", e);
            return;
        }
        log.info("计算热文章分值完成，耗时:{}ms", System.currentTimeMillis() - start);
    }
}
