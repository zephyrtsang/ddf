package com.yelink.dfs.constant.target;

import lombok.Getter;

/**
 * 模型统计的配置情况 类型
 * @author idea
 */
public enum ModelStatConfigSituationEnum {

    /**
     *
     */
    YES( "已配置"),
    NO("未配置"),
    ;
    @Getter
    private final String name;

    ModelStatConfigSituationEnum(String name) {
        this.name = name;
    }
    public static String getNameByFlag(boolean flag) {
        return (flag? YES : NO).name;
    }

}
