package com.yelink.dfscommon.constant.ams;


import java.util.Arrays;

/**
 * @Description: 采购退料申请状态枚举
 * @Author: Chensn
 * @Date: 2022/10/20
 */
public enum PurchaseReturnApplicationStateEnum {

    /**
     * 状态编码及描述
     * 1-创建 2-生效 3-取消 4-完成 5-关闭
     */
    CREATED(1, "创建"),
    RELEASED(2, "生效"),
    COMPLETE(3, "完成"),
    CLOSE(4, "关闭"),
    CANCEL(5, "取消");


    private int code;
    private String name;

    PurchaseReturnApplicationStateEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
    public static Object getByName(String stateName) {
        if(stateName == null){
            return null;
        }
        return Arrays.stream(PurchaseReturnApplicationStateEnum.values()).filter(v -> stateName.equals(v.getName())).findFirst().orElse(null);
    }

    public static String getNameByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PurchaseReturnApplicationStateEnum stateEnum : PurchaseReturnApplicationStateEnum.values()) {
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
        for (PurchaseReturnApplicationStateEnum stateEnum : PurchaseReturnApplicationStateEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }
}
