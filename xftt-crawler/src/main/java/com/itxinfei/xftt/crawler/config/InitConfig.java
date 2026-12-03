package com.itxinfei.xftt.crawler.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@ComponentScan({"com.itxinfei.xftt.common.common.init", "com.itxinfei.xftt.common.mysql.core",
        "com.itxinfei.xftt.common.kafka","com.itxinfei.xftt.common.quartz"})
@EnableScheduling
public class InitConfig {
}
