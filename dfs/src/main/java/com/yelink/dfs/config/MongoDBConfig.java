package com.yelink.dfs.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.DefaultMongoTypeMapper;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Configuration
//@EnableAsync
public class MongoDBConfig {

    @Value("${spring.data.mongodb.uri}")
    private String mongoUri;

    // 懒加载MongoClient，避免启动时连接
    @Lazy
    @Bean
    public MongoClient mongoClient() {
        ConnectionString connectionString = new ConnectionString(mongoUri);
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .build();
        return MongoClients.create(settings);
    }

    @Lazy
    @Bean
    public MongoTemplate mongoTemplate(MongoDatabaseFactory databaseFactory,
                                       MappingMongoConverter mappingMongoConverter) {
        return new MongoTemplate(databaseFactory, mappingMongoConverter);
    }

    @Lazy
    @Bean
    public MongoDatabaseFactory mongoDatabaseFactory(MongoClient mongoClient) {
        return new SimpleMongoClientDatabaseFactory(mongoClient, getDatabaseNameFromUri());
    }

    @Lazy
    @Bean
    public MappingMongoConverter mappingMongoConverter(MongoDatabaseFactory databaseFactory,
                                                       MongoMappingContext mongoMappingContext) {
        DefaultDbRefResolver dbRefResolver = new DefaultDbRefResolver(databaseFactory);
        MappingMongoConverter converter = new MappingMongoConverter(dbRefResolver, mongoMappingContext);

        // 关键配置：设置类型映射器为null，去除_class字段
        converter.setTypeMapper(new DefaultMongoTypeMapper(null));

        return converter;
    }

    @Lazy
    @Bean
    public MongoMappingContext mongoMappingContext() {
        MongoMappingContext context = new MongoMappingContext();
        // 关键配置：开启自动索引创建
        context.setAutoIndexCreation(true);
        return context;
    }

    // 异步初始化MongoDB连接
    @Async
    public CompletableFuture<Boolean> initMongoDBConnection() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // 尝试获取数据库连接来验证连接是否成功
                MongoClient client = mongoClient();
                client.listDatabaseNames().first();
                return true;
            } catch (Exception e) {
                // 连接失败，记录日志并返回false
                return false;
            }
        });
    }

    // 从连接URI中提取数据库名称
    private String getDatabaseNameFromUri() {
        ConnectionString connectionString = new ConnectionString(mongoUri);
        return connectionString.getDatabase();
    }
}
