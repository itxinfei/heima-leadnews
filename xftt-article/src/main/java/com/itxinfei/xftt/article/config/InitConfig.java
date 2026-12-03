package com.itxinfei.xftt.article.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@ComponentScan({"com.itxinfei.xftt.common.mysql.core","com.itxinfei.xftt.common.common.init","com.itxinfei.xftt.common.kafka","com.itxinfei.xftt.common.kafkastream","com.itxinfei.xftt.common.elasticsearch","com.itxinfei.xftt.common.mongo","com.itxinfei.xftt.common.web.inner"})
@EnableScheduling
public class InitConfig {
}
