package com.yelink.dfscommon.common.unit.config;

import com.yelink.dfscommon.common.unit.service.UnitFormatService;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 需要反序列化的精度 的方法, 加在接口方法上面
 * 配合 {@link UnitFormatService}类 使用
 * @author shiqidi
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface UnitFormatMethod {
    MethodType[] value() default {MethodType.REQUEST, MethodType.RESPONSE};
    enum MethodType {
        /**
         * 请求
         */
        REQUEST,

        /**
         * 响应
         */
        RESPONSE,
        ;
    }
}
