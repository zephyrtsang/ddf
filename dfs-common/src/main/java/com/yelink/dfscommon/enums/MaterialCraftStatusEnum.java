package com.yelink.dfscommon.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 物料工艺状态枚举
 * @author xuxinyu
 * @date 2025/9/25 12:04
 */
@Getter
@AllArgsConstructor
public enum MaterialCraftStatusEnum {

    /**
     * 无工艺
     */
    NO_CRAFT(0, "无"),

    /**
     * 有工艺（有具体工艺时显示此状态，包括既有工艺模板又有具体工艺的情况）
     */
    HAS_CRAFT(1, "已关联工艺"),

    /**
     * 已关联工艺模板
     */
    HAS_TEMPLATE(2, "已关联工艺模板");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 状态名称
     */
    private final String name;

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return MaterialCraftStatusEnum
     */
    public static MaterialCraftStatusEnum getByCode(Integer code) {
        if (code == null) {
            return NO_CRAFT;
        }
        for (MaterialCraftStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return NO_CRAFT;
    }

    /**
     * 根据状态码获取状态名称
     *
     * @param code 状态码
     * @return 状态名称
     */
    public static String getNameByCode(Integer code) {
        return getByCode(code).getName();
    }

    /**
     * 判断是否有工艺（包括具体工艺和工艺模板）
     *
     * @param code 状态码
     * @return true-有工艺，false-无工艺
     */
    public static boolean hasCraft(Integer code) {
        MaterialCraftStatusEnum status = getByCode(code);
        return status == HAS_CRAFT || status == HAS_TEMPLATE;
    }

    /**
     * 判断是否有具体工艺
     *
     * @param code 状态码
     * @return true-有具体工艺，false-无具体工艺
     */
    public static boolean hasDirectCraft(Integer code) {
        return getByCode(code) == HAS_CRAFT;
    }

    /**
     * 判断是否只有工艺模板
     *
     * @param code 状态码
     * @return true-只有工艺模板，false-无或有具体工艺
     */
    public static boolean hasOnlyTemplate(Integer code) {
        return getByCode(code) == HAS_TEMPLATE;
    }
}
