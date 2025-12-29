package com.yelink.dfscommon.common.validate;

import com.yelink.dfscommon.constant.Constant;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
// 指定验证器，来验证用户输入是否满足自己的规则
@Constraint(validatedBy = FieldValueValidator.class)
public @interface FieldValueValidate {

    /**
     * 分隔符, 不输入则默认为逗号
     */
    String delimiter() default Constant.SEP;

    /**
     * 正则表达式，用于校验输入数据是否合法
     * 不输入则默认为校验数字
     */
    String regex() default "";

    String message() default "字段非法，请找开发定位";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
