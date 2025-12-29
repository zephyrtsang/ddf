package com.yelink.dfscommon.utils;

import com.alibaba.fastjson.JSON;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

@Slf4j
public class CommonUtils {

    /**
     * 获取 request
     *
     * @return
     */
    public static HttpServletRequest getRequest() {
        try {
            RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
            if (null != attributes) {
                return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            }
        } catch (Exception e) {
            log.error("", e);
        }
        return null;
    }

    /**
     * 将类中的属性和属性值解析成 key-value 形式, 属性值为null或为空不做处理
     * 注意：继承自其他类的属性不做处理，value值是json格式
     *
     * @param target                要解析的实体类
     * @param excludeAttributeNames 不需要解析的属性名
     */
    public static <T> Map<String, String> parseAttributeMap(T target, String... excludeAttributeNames) {
        Map<String, String> map = new HashMap<>(16);

        List<String> excludeFieldNames = new ArrayList<>(Arrays.asList(excludeAttributeNames));
        Class<?> aClass = target.getClass();
        Field[] declaredFields = aClass.getDeclaredFields();
        try {
            for (Field field : declaredFields) {
                field.setAccessible(true);
                String fieldName = field.getName();

                String fieldValueStr;
                Object fieldValue = field.get(target);
                if (Objects.isNull(fieldValue) || excludeFieldNames.contains(fieldName)) {
                    continue;
                } else {
                    fieldValueStr = JSON.toJSONString(fieldValue);
                }
                map.put(fieldName, fieldValueStr);
            }
            return map;
        } catch (IllegalAccessException e) {
            throw new ResponseException("对象解析属性出错");
        }
    }

    public static String getAlarmKey(String aggregateCode, String type) {
        //通过前缀+告警聚合码生成一个唯一的key
        return RedisKeyPrefix.ALARM + type + aggregateCode;
    }

    /**
     * 将map中的值赋值给对象, key:对象属性,value:对象属性值
     * 注意:继承自其他类的属性不做处理,对象中的属性名一定要和map中的key对应
     */
    public static <T> T parseObject(Map<String, String> attributeMap, Class<T> cls) {
        try {
            T instance = cls.getDeclaredConstructor().newInstance();
            Field[] declaredFields = cls.getDeclaredFields();
            for (Field field : declaredFields) {
                field.setAccessible(true);
                Class<?> fieldType = field.getType();
                String fieldName = field.getName();

                Object fieldValue;
                String fieldValueStr = attributeMap.get(fieldName);
                if (StringUtils.isEmpty(fieldValueStr)) {
                    continue;
                } else if (fieldType == String.class) {
                    fieldValue = JSON.parseObject(fieldValueStr, String.class);
                } else if (fieldType == Boolean.class) {
                    fieldValue = JSON.parseObject(fieldValueStr, Boolean.class);
                } else if (fieldType == List.class) {
                    fieldValue = JSON.parseObject(fieldValueStr, List.class);
                } else if (fieldType == Double.class) {
                    fieldValue = JSON.parseObject(fieldValueStr, Double.class);
                } else {
                    fieldValue = JSON.parse(fieldValueStr);
                }
                field.set(instance, fieldValue);
            }
            return instance;
        } catch (Exception e) {
            log.error("对象解析属性出错,", e);
            throw new ResponseException("对象解析属性出错");
        }
    }

    /**
     * <p>
     * 可用于stream，根据对象属性进行去重
     * eg: filter(distinctPredicate(User::getName))
     * </p>
     * 注：这里使用HashMap作为容器,不能在并行流parallel下使用。concurrentHashMap不能放置空元素，故不采用
     */
    public static  <K, V> Predicate<K> distinctPredicate(Function<K, V> function){
        HashMap<V, Boolean> map = new HashMap<>(16);
        return (t)-> null == map.putIfAbsent(function.apply(t), true);

    }

    /**
     * 获取SKUID
     * @return
     */
    public static Integer getSkuId(Integer skuId) {
        return skuId == null ? Constant.ZERO : skuId;
    }
}
