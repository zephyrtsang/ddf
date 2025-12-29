package com.yelink.dfscommon.cache;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

/**
 * 缓存数据
 * @author idea
 *
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RedisCache {

    /**
     * 过期时间
     */
    long timeOut() default 30;

    /**
     * 过期单位
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 缓存前缀
     */
    String prefix() default "";
}