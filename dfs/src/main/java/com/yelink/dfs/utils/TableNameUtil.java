package com.yelink.dfs.utils;

import com.baomidou.mybatisplus.annotation.TableName;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * TableName注解工具类
 * @author idea
 */
public class TableNameUtil {
    
    private static final Map<String, Class<?>> TABLE_CLASS_CACHE = new HashMap<>(16);
    
    /**
     * 根据表名获取对应的Class对象
     * @param tableName 表名
     * @param basePackage 需要扫描的基础包路径
     * @return 对应的Class对象，如果未找到返回null
     */
    public static Class<?> getClassByTableName(String tableName, String basePackage) {
        // 先从缓存中获取
        if (TABLE_CLASS_CACHE.containsKey(tableName)) {
            return TABLE_CLASS_CACHE.get(tableName);
        }

        try {
            // 创建类路径扫描器
            ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
            // 只扫描带有@TableName注解的类
            scanner.addIncludeFilter(new AnnotationTypeFilter(TableName.class));
            
            // 扫描指定包下的所有类
            Set<BeanDefinition> beanDefinitions = scanner.findCandidateComponents(basePackage);
            
            // 遍历所有带有@TableName注解的类
            for (BeanDefinition beanDefinition : beanDefinitions) {
                String className = beanDefinition.getBeanClassName();
                Class<?> clazz = Class.forName(className);
                TableName tableNameAnnotation = clazz.getAnnotation(TableName.class);
                
                if (tableNameAnnotation != null && tableName.equals(tableNameAnnotation.value())) {
                    // 找到匹配的类，加入缓存并返回
                    TABLE_CLASS_CACHE.put(tableName, clazz);
                    return clazz;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return null;
    }

    /**
     * 获取指定包下所有带有@TableName注解的类
     * @param basePackage 需要扫描的基础包路径
     * @return 表名和Class的映射关系
     */
    public static Map<String, Class<?>> getAllTableNameClasses(String basePackage) {
        Map<String, Class<?>> result = new HashMap<>(16);
        
        try {
            ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
            scanner.addIncludeFilter(new AnnotationTypeFilter(TableName.class));
            
            Set<BeanDefinition> beanDefinitions = scanner.findCandidateComponents(basePackage);
            
            for (BeanDefinition beanDefinition : beanDefinitions) {
                String className = beanDefinition.getBeanClassName();
                Class<?> clazz = Class.forName(className);
                TableName tableNameAnnotation = clazz.getAnnotation(TableName.class);
                
                if (tableNameAnnotation != null) {
                    result.put(tableNameAnnotation.value(), clazz);
                    // 同时更新缓存
                    TABLE_CLASS_CACHE.put(tableNameAnnotation.value(), clazz);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return result;
    }
    
    /**
     * 清除缓存
     */
    public static void clearCache() {
        TABLE_CLASS_CACHE.clear();
    }
} 