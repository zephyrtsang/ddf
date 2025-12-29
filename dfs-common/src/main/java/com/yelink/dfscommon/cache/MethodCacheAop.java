package com.yelink.dfscommon.cache;

import cn.hutool.core.collection.CollUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Slf4j
@Component
@Aspect
public class MethodCacheAop {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Pointcut("@annotation(com.yelink.dfscommon.cache.RedisCache)")
    public void logPointCut() {}

    // 定义null值标记
    private static final String NULL_MARKER = "##NULL##";

    private static final String GET_OR_CHECK_SCRIPT =
            "local value = redis.call('GET', KEYS[1]) " +
                    "if value == false then " +
                    "    return {2} " + // key不存在
                    "end " +
                    "return {1, value} "; // 总是返回值和状态1

    @SuppressWarnings("unchecked")
    @Around("logPointCut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {

        // 获取注解的配置
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RedisCache config = method.getAnnotation(RedisCache.class);

        // 构建缓存的前缀
        String prefix = config.prefix();
        if(StringUtils.isEmpty(prefix)) {
            //访问的类的类名
            String className = signature.getDeclaringType().getSimpleName();
            //正在执行的方法名
            String methodName = signature.getName();
            prefix = className + "_" + methodName;
        }
        //获取执行方法的参数列表
        Object[] args = joinPoint.getArgs();
        String params = Arrays.stream(args).filter(Objects::nonNull).map(Object::toString).collect(Collectors.joining(","));

        //加上参数值作为唯一的key
        String key = prefix + ":" + params;
        log.debug("MethodCache key: {}", key);

        try {
            RedisScript<List> script = RedisScript.of(GET_OR_CHECK_SCRIPT, List.class);
            List<Object> result = redisTemplate.execute(script, Collections.singletonList(key), Collections.singletonList(NULL_MARKER));
            if (CollUtil.isNotEmpty(result) && result.size() >= 2) {
                Long status = (Long) result.get(0);
                Object value = result.get(1);
                if (status == 1) {
                    return NULL_MARKER.equals(value)? null : value; // 在Java端判断是否为NULL标记
                }
            }
        } catch (Exception e) {
            log.error("Lua脚本执行异常, key={}, msg={}", key, e.getMessage());
            // 降级处理：直接尝试获取
            try {
                Object o = redisTemplate.opsForValue().get(key);
                if (o != null) {
                    return o;
                }
            } catch (Exception ex) {
                log.error("降级获取缓存异常, key={}", key, ex);
            }
        }

        Object result = joinPoint.proceed();
        try {
            if (result != null) {
                redisTemplate.opsForValue().set(key, result, config.timeOut(), config.timeUnit());
            } else {
                // 使用特殊标记缓存null值，避免二义性
                redisTemplate.opsForValue().set(key, NULL_MARKER, config.timeOut(), config.timeUnit());
            }
        } catch (Exception e) {
            log.error("缓存数据到redis异常, key={}, msg={}", key, e.getMessage());
        }
        return result;
    }


}