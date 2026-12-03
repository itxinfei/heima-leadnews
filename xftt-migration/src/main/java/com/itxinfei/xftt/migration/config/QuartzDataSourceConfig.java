package com.itxinfei.xftt.migration.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.quartz.autoconfigure.SchedulerFactoryBeanCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * 给 Quartz 注入本项目数据源。
 *
 * 背景：Boot 4 的 QuartzProperties 已移除 dataSource/jdbc 字段，且本项目的 QuartzProperties
 * 由 common 的 QuartzConfig 手工创建（@Primary），Boot 无法据此推断数据源，
 * LocalDataSourceJobStore 会因取不到 DataSource 而在启动时报 “There is no DataSource named 'null'”。
 * 官方扩展点是 SchedulerFactoryBeanCustomizer，这里显式把 mysqlCoreDataSource 交给调度器。
 *
 * @author xinfei
 */
@Configuration
public class QuartzDataSourceConfig {

    @Bean
    public SchedulerFactoryBeanCustomizer quartzDataSourceCustomizer(
            @Qualifier("mysqlCoreDataSource") DataSource dataSource) {
        return factory -> factory.setDataSource(dataSource);
    }
}
