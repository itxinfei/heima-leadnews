package com.itxinfei.xftt.admin.config;

import org.springframework.boot.web.server.servlet.context.ServletComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ServletComponentScan("com.itxinfei.xftt.common.web.admin.security")
public class SecurityConfig {
}
