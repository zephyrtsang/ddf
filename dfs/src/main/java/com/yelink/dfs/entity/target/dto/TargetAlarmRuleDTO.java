package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.constant.target.OperatorEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

import java.util.Optional;

/**
 * 指标告警规则
 * @author shiqidi
 */
@Data
@ToString
public class TargetAlarmRuleDTO {

    /**
     * 表字段
     */
    @NotEmpty
    private String fieldCode;

    /**
     * 操作符枚举: GT-大于, GE-大于等于, LT-小于，LE-小于等于，NE-不等于，EQ-等于
     */
    @NotNull
    private OperatorEnum operator;

    public String getOperatorName() {
        return Optional.ofNullable(operator).map(OperatorEnum::getName).orElse(null);
    }

    /**
     * 对比内容
     */
    @NotEmpty
    private String compareValue;

}
