package com.yelink.dfscommon.constant.dfs.barcode;


import java.util.Map;

/**
 * @Description: 单据打印类型枚举
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum OrderPrintTypeEnum {

    /**
     * 类型编码及描述
     */
    WORK_ORDER_NUMBER("workOrderNumber", "生产工单号"),
    PRODUCT_ORDER_NUMBER("productOrderNumber", "生产订单号"),
    ;

    private String code;
    private String name;
    public static Map<String, String> map;

    OrderPrintTypeEnum(String code, String name) {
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
        for (OrderPrintTypeEnum stateEnum : OrderPrintTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (OrderPrintTypeEnum stateEnum : OrderPrintTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

}
