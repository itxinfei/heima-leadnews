package com.itxinfei.xftt.admin.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@ComponentScan({"com.itxinfei.xftt.common.mysql.core","com.itxinfei.xftt.common.common.init","com.itxinfei.xftt.common.quartz"})
@MapperScan("com.itxinfei.xftt.admin.dao")
@EnableScheduling
public class InitConfig {
}
