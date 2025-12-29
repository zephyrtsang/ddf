package com.yelink.dfs.constant.target;

import com.yelink.dfscommon.entity.CommonEnumInterface;
import lombok.Getter;

/**
 * 指标告警-类型
 * @author idea
 */
public enum TargetAlarmTypeEnum implements CommonEnumInterface {
    /**
     * 工单
     */
    RULE("规则"),
    /**
     * 订单
     */
    SCRIPT("脚本"),
    ;
    @Getter
    private final String name;

    TargetAlarmTypeEnum(String name) {
        this.name = name;
    }

    @Override
    public Object getCode() {
        return name();
    }
}
