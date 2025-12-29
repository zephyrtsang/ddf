package com.yelink.dfs.constant.target;

import com.yelink.dfscommon.entity.CommonEnumInterface;
import lombok.Getter;

/**
 * 指标告警-规则类型
 * @author idea
 */
public enum TargetAlarmRuleTypeEnum implements CommonEnumInterface {
    /**
     * 工单
     */
    OR("或"),
    /**
     * 订单
     */
    AND("且"),
    ;
    @Getter
    private final String name;

    TargetAlarmRuleTypeEnum(String name) {
        this.name = name;
    }

    @Override
    public Object getCode() {
        return name();
    }
}
