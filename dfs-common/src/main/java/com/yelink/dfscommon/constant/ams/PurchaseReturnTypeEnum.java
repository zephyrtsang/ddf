package com.yelink.dfscommon.constant.ams;


/**
 * @Description: 采购退料申请单关联单据类型
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum PurchaseReturnTypeEnum {

    /**
     *
     *默认为空
     */
    PURCHASE("purchase", "采购入库单"),
    OTHER("", "无");

    private String type;
    private String name;

    PurchaseReturnTypeEnum(String type, String name) {
        this.type = type;
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public static String getNameByType(String type) {
        if (type == null) {
            return null;
        }
        for (PurchaseReturnTypeEnum stateEnum : PurchaseReturnTypeEnum.values()) {
            if (stateEnum.type.equals(type)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static String getTypeByName(String name) {
        for (PurchaseReturnTypeEnum stateEnum : PurchaseReturnTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.type;
            }
        }
        return null;
    }
}
