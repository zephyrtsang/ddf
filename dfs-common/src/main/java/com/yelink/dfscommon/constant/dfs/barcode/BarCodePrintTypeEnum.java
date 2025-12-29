package com.yelink.dfscommon.constant.dfs.barcode;


import java.util.Map;

/**
 * @Description: 其他打印类型枚举
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum BarCodePrintTypeEnum {

    /**
     * 类型编码及描述
     */
    PURCHASE_RECEIPT_BATCH("purchase", "采购收货批次"),
    WORK_ORDER_BATCH("finished", "生产批次号"),
    PICK_OUTBOUND_BATCH("pickOutboundBatch", "生产领料出库批次"),
    ;

    private String code;
    private String name;
    public static Map<String, String> map;

    BarCodePrintTypeEnum(String code, String name) {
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
        for (BarCodePrintTypeEnum stateEnum : BarCodePrintTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (BarCodePrintTypeEnum stateEnum : BarCodePrintTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

}
