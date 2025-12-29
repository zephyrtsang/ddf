package com.yelink.dfs.constant.target;


import com.baomidou.mybatisplus.annotation.EnumValue;
import org.apache.commons.lang3.StringUtils;

/**
 * @Description: 指标组数据来源类型  枚举
 * @Author: zhuangwq
 * @Date: 2022/12/12
 */
public enum TargetModelDataSourceTypeEnum {

    /**
     * 指标组数据来源类型  枚举
     */
    SQL("sql", "定时计算"),
    VIEW("view", "仅查询"),
    INNER("inner", "内置"),
    API("api", "api"),
    ;

    @EnumValue
    private String code;
    private String name;

    TargetModelDataSourceTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByCode(String code) {
        if (code == null) {
            return null;
        }
        for (TargetModelDataSourceTypeEnum stateEnum : TargetModelDataSourceTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }
    public static TargetModelDataSourceTypeEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (TargetModelDataSourceTypeEnum stateEnum : TargetModelDataSourceTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        for (TargetModelDataSourceTypeEnum stateEnum : TargetModelDataSourceTypeEnum.values()) {
            if (stateEnum.name.equals(name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

}
