package com.yelink.dfscommon.constant.ams;


/**
 * @Description: 收货类型枚举
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum ReceiptTypeEnum {

    /**
     * 状态编码及描述
     * 1-创建 2-生效 3-完成 4-关闭 5-取消
     */
    PURCHASE("purchase", "采购订单"),
    OTHER("other", "其他批量收货");

    private String type;
    private String name;

    ReceiptTypeEnum(String type, String name) {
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
        for (ReceiptTypeEnum stateEnum : ReceiptTypeEnum.values()) {
            if (stateEnum.type.equals(type)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static String getTypeByName(String name) {
        for (ReceiptTypeEnum stateEnum : ReceiptTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.type;
            }
        }
        return null;
    }
}
