package com.yelink.dfscommon.common.sort;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 用于定义DTO某个字段是否可进行排序
 * 配合 {@link Sortable}的实现类 使用
 * @author shiqidi
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SortField {


    /**
     * 如需指向特定的实体类字段，可配置此项
     * 默认空字符（如：createStartTime -> createTime）
     * 详见{@link Sortable#columnSet()}
     */
    String column() default "";

    /**
     * 如需指向特定的表字段，可配置此项
     * 默认使用(驼峰->下划线)规则
     * @return
     */
    String tableColumn() default "";
}
