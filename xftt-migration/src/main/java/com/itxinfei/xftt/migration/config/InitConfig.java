package com.itxinfei.xftt.migration.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@ComponentScan({"com.itxinfei.xftt.common.common.init","com.itxinfei.xftt.common.mongo","com.itxinfei.xftt.common.mysql.core", "com.itxinfei.xftt.common.quartz","com.itxinfei.xftt.common.hbase","com.itxinfei.xftt.common.kafka"})
@EnableScheduling
public class InitConfig {
}