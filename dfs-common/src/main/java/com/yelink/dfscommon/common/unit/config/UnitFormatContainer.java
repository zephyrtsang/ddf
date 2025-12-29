package com.yelink.dfscommon.common.unit.config;

import com.yelink.dfscommon.common.unit.service.UnitFormatService;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 需要反序列化的精度字段 的容器, 标记在对象的字段上
 * 支持集合
 * 配合 {@link UnitFormatService}类 使用
 * @author shiqidi
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface UnitFormatContainer {

}
