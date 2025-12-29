package com.yelink.dfs.constant.target;

/**
 * @author zhuangwq
 * @description 组合指标规则枚举
 * @Date 2022/5/9
 */
public enum CombineTargetRuleEnum {

    /**
     * 组合指标规则枚举
     */

    RECENT("recent", "时间最近"),
    FARTHEST("farthest", "时间最远"),
    AVG("avg", "平均值"),
    MAX("max", "数值最大"),
    MIN("min", "数值最小"),

    ;

    private String code;
    private String name;

    CombineTargetRuleEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getType() {
        return name;
    }

    public static CombineTargetRuleEnum getByCode(String code) {
        for (CombineTargetRuleEnum ruleEnum : CombineTargetRuleEnum.values()) {
            if (code.equals(ruleEnum.getCode())) {
                return ruleEnum;
            }
        }
        return null;
    }

    public static String getNameByCode(String code) {
        if (code == null) {
            return null;
        }
        for (CombineTargetRuleEnum targetShowTypeEnum : CombineTargetRuleEnum.values()) {
            if (targetShowTypeEnum.code.equals(code)) {
                return targetShowTypeEnum.name;
            }
        }
        return null;
    }

}
