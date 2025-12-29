package com.yelink.dfscommon.constant.dfs.code;

import com.yelink.dfscommon.entity.CommonEnumInterface;

/**
 * 条码入库状态
 *
 * @author yangyang
 * @Date 2022/4/1 9:50
 */
public enum CodeWarehouseStateEnum implements CommonEnumInterface {

    PENDING_STOCK("1","待入库"),
    IN_STOCK("2","已入库"),
    ;

    private String code;
    private String name;

    CodeWarehouseStateEnum(String code, String name) {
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
        for (CodeWarehouseStateEnum stateEnum : CodeWarehouseStateEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (CodeWarehouseStateEnum stateEnum : CodeWarehouseStateEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }
}
