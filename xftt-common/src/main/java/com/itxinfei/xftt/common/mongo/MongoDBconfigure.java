package com.itxinfei.xftt.common.mongo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Configuration
@PropertySource("classpath:mongo.properties")
public class MongoDBconfigure {

    @Value("${mongo.host}")
    private String host;
    @Value("${mongo.port}")
    private int port;
    @Value("${mongo.dbname}")
    private String dbName;
    /** 账号密码可缺省：本地/测试环境若 mongod 未开启认证则留空 */
    @Value("${mongo.username:}")
    private String username;
    @Value("${mongo.password:}")
    private String password;

    @Bean
    public MongoTemplate getMongoTemplate() {
        return new MongoTemplate(getSimpleMongoDbFactory());
    }

    public SimpleMongoClientDatabaseFactory getSimpleMongoDbFactory() {
        String uri;
        if (StringUtils.hasText(username)) {
            // 密码含特殊字符时必须编码，否则连接串解析失败
            String encodePwd = URLEncoder.encode(password, StandardCharsets.UTF_8);
            uri = "mongodb://" + username + ":" + encodePwd + "@" + host + ":" + port;
        } else {
            uri = "mongodb://" + host + ":" + port;
        }
        MongoClient client = MongoClients.create(uri);
        return new SimpleMongoClientDatabaseFactory(client, dbName);
    }
}
