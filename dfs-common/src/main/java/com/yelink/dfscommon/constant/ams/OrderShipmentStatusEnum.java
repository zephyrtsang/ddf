package com.yelink.dfscommon.constant.ams;

/**
 * @author sunwu
 * @Date 2022/9/1 11:32
 */
public enum OrderShipmentStatusEnum {
    /**
     * 订单发货状态（0-未发货  1-已发货 2-部分发货）'
     */
    NOT_SHIPPED(0, "未发货"),
    SHIPPED(1, "已发货"),
    PART_SHIPPED(2, "部分发货");

    private final int code;
    private final String name;

    OrderShipmentStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }


    public static String getNameByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OrderShipmentStatusEnum stateEnum : OrderShipmentStatusEnum.values()) {
            if (stateEnum.code == code) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static Integer getCodeByName(String name) {
        if(name == null){
            return null;
        }
        for (OrderShipmentStatusEnum stateEnum : OrderShipmentStatusEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }
}
