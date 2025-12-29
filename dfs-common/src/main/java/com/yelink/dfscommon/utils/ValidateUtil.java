package com.yelink.dfscommon.utils;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <P>自定义带分组(判断是否内部嵌套时也分组)的校验工具</P>
 * @author idea
 */
@Slf4j
public class ValidateUtil {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    public static <T> void valid(T o, Class<?> group) {
        // 1 校验一
        Set<ConstraintViolation<T>> validations = group == null? VALIDATOR.validate(o) : VALIDATOR.validate(o, group);
        List<String> errorMsg = validations.stream()
                .map(e -> e.getPropertyPath().toString() + e.getMessage())
                .collect(Collectors.toList());
        if(CollUtil.isNotEmpty(errorMsg)) {
            throw new ResponseException(errorMsg.toString());
        }
    }
}
