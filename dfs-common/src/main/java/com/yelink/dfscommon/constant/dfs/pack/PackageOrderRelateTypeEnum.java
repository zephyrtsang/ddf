package com.yelink.dfscommon.constant.dfs.pack;

import com.yelink.dfscommon.entity.CommonEnumInterface;
import org.apache.commons.lang3.StringUtils;

/**
 * @Description: 包装工单关联类型枚举
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum PackageOrderRelateTypeEnum implements CommonEnumInterface {

    /**
     * 类型
     */
    PRODUCT_ORDER("productOrder", "生产订单"),
    ;
    private String code;
    private String name;

    PackageOrderRelateTypeEnum(String code, String name) {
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
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (PackageOrderRelateTypeEnum stateEnum : PackageOrderRelateTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        for (PackageOrderRelateTypeEnum stateEnum : PackageOrderRelateTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }
}

