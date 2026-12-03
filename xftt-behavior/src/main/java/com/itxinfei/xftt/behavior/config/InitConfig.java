package com.itxinfei.xftt.behavior.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan({"com.itxinfei.xftt.common.common.init","com.itxinfei.xftt.common.kafka","com.itxinfei.xftt.common.web.inner"})
public class InitConfig {
}
