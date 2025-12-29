package com.yelink.dfscommon.common.validate;

import org.apache.commons.lang3.StringUtils;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * @author zhuang
 * @description
 * @Date 2024/4/24
 */
public class FieldValueValidator implements ConstraintValidator<FieldValueValidate, String> {

    private FieldValueValidate fieldValueValidate;

    @Override
    public void initialize(FieldValueValidate constraintAnnotation) {
        this.fieldValueValidate = constraintAnnotation;
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        if (StringUtils.isBlank(value)) {
            return true;
        }
        // 获取逗号分隔的值
        String[] values = value.split(fieldValueValidate.delimiter(), -1);
        for (String s : values) {
            // 判断逗号分隔的值是否为空，避免前端可能传",1,"这种异常值
            if (StringUtils.isBlank(s)) {
                return false;
            }
            // 判断分隔后的数据是否合法，避免前端可能传",aaa,1"这种非正则通过的异常值
            if (StringUtils.isNotBlank(fieldValueValidate.regex()) && !s.matches(fieldValueValidate.regex())) {
                return false;
            }
        }
        return true;
    }

}
