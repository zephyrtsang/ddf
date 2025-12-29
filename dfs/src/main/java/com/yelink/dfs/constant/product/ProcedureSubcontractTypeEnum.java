package com.yelink.dfs.constant.product;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @Description: 工序委外类型
 * @Author: zhuangwq
 * @Date: 2021/04/08
 */
public enum ProcedureSubcontractTypeEnum {

    /**
     * 是否为委外工序
     * 0：否、1：完全、2：部分
     */
    NO(0, "不委外"),
    ALL(1, "完全委外"),
    PART(2, "部分委外"),
    ;

    @EnumValue
    private Integer code;
    private String name;

    ProcedureSubcontractTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ProcedureSubcontractTypeEnum typeEnum : ProcedureSubcontractTypeEnum.values()) {
            if (code.equals(typeEnum.code)) {
                return typeEnum.name;
            }
        }
        return null;
    }

}
