package com.yelink.dfs.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.yelink.wechat.client.provider.RedisTokenStore;
import com.yelink.wechat.client.provider.TokenStore;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Objects;

/**
 * redis配置类
 *
 * @author shuang
 */
@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory, Jackson2JsonRedisSerializer<?> jackson2JsonRedisSerializer) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // key的序列化
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringRedisSerializer);
        template.setHashKeySerializer(stringRedisSerializer);
        // value的序列化
        template.setValueSerializer(jackson2JsonRedisSerializer);
        template.setHashValueSerializer(jackson2JsonRedisSerializer);

        template.afterPropertiesSet();

        return template;
    }

    @Bean
    public Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer() {
        Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer<>(Object.class);
        ObjectMapper om = new ObjectMapper();
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        om.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY);
        jackson2JsonRedisSerializer.setObjectMapper(om);
        return jackson2JsonRedisSerializer;
    }

    @Bean
    public TokenStore tokenStore(RedisConnectionFactory connectionFactory) {
        //企业微信token存储在redis中
        RedisTokenStore redisTokenStore = new RedisTokenStore(connectionFactory);
        return redisTokenStore;
    }


    @Bean
    RedisMessageListenerContainer container(RedisConnectionFactory connectionFactory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        return container;
    }

    /**
     * redis缓存管理器
     */
    @Bean
    public CacheManager screenCacheManager(RedisTemplate<String, Object> template) {
        return RedisCacheManager.RedisCacheManagerBuilder
                //Redis链接工厂
                .fromConnectionFactory(Objects.requireNonNull(template.getConnectionFactory()))
                // 默认缓存 过期时间配置1h
                //.cacheDefaults(getCacheConfigurationWithTtl(60 * 60))
                // 生产大屏缓存 过期时间
                .withCacheConfiguration("dfs_screen_information", getCacheConfigurationWithTtl(5))
                //.withCacheConfiguration("dfs_screen_work_order_list", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("dfs_screen_plan_rate", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("dfs_screen_record_out_put", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("dfs_screen_alarm", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("dfs_screen_hand_up_work_order_count", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("dfs_screen_work_order_achieve", getCacheConfigurationWithTtl(5))
                // 大屏页面缓存 过期时间
                .withCacheConfiguration("screen_work_order_by_state", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_material_by_code", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_alarm_device_not_null", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_device_by_code", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_work_order_by_num", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_finish_count_in_this_year", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_device_list", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_manual_collection_on_day", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_model_by_name", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_line_by_model_id", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_device_by_line_id", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_work_order_list", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_parent_work_order_on_day", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_grid_by_device_id", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_grid_by_work_order_num", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_grid_oee", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_grid_beat", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_grid_target_data", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_grid_day_count_by_line", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_input_output_today", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_work_order_remarks", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_product_maintenance", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_poor_station_data", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_yield_record", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_order_information", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_work_order", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_alarm_list", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_line_detail", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_line_list", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_grid_list", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_layout", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_yield_oee", getCacheConfigurationWithTtl(5))
                //.withCacheConfiguration("screen_product_unqualified", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_today_data", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_list_facilities_beat", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_work_order_in_work", getCacheConfigurationWithTtl(5))
                //产线产出统计分析大屏
                .withCacheConfiguration("screen_line_output_by_grid", getCacheConfigurationWithTtl(5))
                //产线故障统计分析大屏
                .withCacheConfiguration("screen_line_device_fault", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_inflation_compliance_rate", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_list_report_grade", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_overview_energy_consumption", getCacheConfigurationWithTtl(5))
                .withCacheConfiguration("screen_input_output_today_by_lines", getCacheConfigurationWithTtl(5))
                //配置同步修改或删除put/evict(事务感知)
                .transactionAware()
                .build();
    }

    /**
     * 缓存配置
     *
     * @param seconds 过期时间 s
     * @return
     */
    private RedisCacheConfiguration getCacheConfigurationWithTtl(long seconds) {
        return RedisCacheConfiguration
                .defaultCacheConfig()
                // 不缓存null值
                .disableCachingNullValues()
                // 缓存数据保存时间设置
                .entryTtl(Duration.ofSeconds(seconds));
    }
}
