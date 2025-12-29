package com.yelink.dfscommon.constant.dfs.barcode;


import java.util.Map;

/**
 * @Description: 其他打印类型枚举
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum SingleItemPrintTypeEnum {

    /**
     * 类型编码及描述
     */
    PRODUCT_FLOW_CODE("productFlowCode", "生产流水码"),
    FINISHED_PRODUCT_CODE("finishedProductCode", "生产成品码"),
    PURCHASE_SINGLE_PRODUCT_CODE("purchaseSingleProductCode", "采购单品码"),
    ORDER_PRODUCT_CODE("orderProductCode", "订单流水码"),
    // bom物料模块是调用 物料标签规则（饶燕生2.23版本  2023-10-16）
    BOM("material", "BOM物料"),
    MATERIAL("material", "物料标签"),
    PACKAGE_PRODUCT_CODE("packageProductCode", "包装成品码"),
    ;

    private String code;
    private String name;
    public static Map<String, String> map;

    SingleItemPrintTypeEnum(String code, String name) {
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
        for (SingleItemPrintTypeEnum stateEnum : SingleItemPrintTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (SingleItemPrintTypeEnum stateEnum : SingleItemPrintTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

}
