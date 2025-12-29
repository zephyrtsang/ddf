package com.yelink.dfs.constant.target;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @Description: 特殊指标枚举
 * @Author: huangxiaocheng
 * @Date: 2021/06/03
 */
public enum SpecialTargetEnum {

    /**
     * 灯检良率
     */
    LAMP_TEST_YIELD("%", "灯检良率", "lampTestYield"),
    ACTUAL_SERVICE_LIFE(null, "实际使用寿命", "actualServiceLife"),
    ;

    @EnumValue
    private String unit;
    private String name;
    private String enName;

    SpecialTargetEnum(String unit, String name, String enName) {
        this.unit = unit;
        this.name = name;
        this.enName = enName;
    }

    public String getCode() {
        return unit;
    }

    public String getName() {
        return name;
    }

    public String getEnName() {
        return enName;
    }

    /**
     * 通过中文名获取英文名
     *
     * @param name
     * @return
     */
    public static String getEnNameByName(String name) {
        if (name == null) {
            return null;
        }
        for (SpecialTargetEnum typeEnum : SpecialTargetEnum.values()) {
            if (typeEnum.name.equals(name)) {
                return typeEnum.enName;
            }
        }
        return null;
    }
}
