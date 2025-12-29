package com.yelink.dfscommon.constant.dfs.code;

/**
 * @author yangyang
 * @Date 2022/4/1 9:50
 */
public enum CodeRelationTypeEnum {
    /**
     * 类型编码及描述
     * 0-创建 1-完成 2-失效
     */
    WORK_ORDER(1,"生产工单", "workOrder"),
    PRODUCT_ORDER(2,"生产订单", "productOrder"),
    SALE_ORDER(3,"销售订单", "saleOrder"),
    PURCHASE_ORDER(4,"采购订单", "purchaseOrder"),
    SUBCONTRACTING_RECEIPT(5,"委外收货单", "subcontractReceiptOrder"),
    PACKAGE_ORDER(6,"包装工单", "packageOrder"),
    PURCHASE_RECEIPT(7,"采购收料单", "purchaseReceipt"),
    REPORTER_RECORDVO(8,"生产工单报工", "reporterRecordVO"),
    ;

    private Integer code;
    private String name;
    private String codeStr;

    CodeRelationTypeEnum(int code, String name, String codeStr) {
        this.code = code;
        this.name = name;
        this.codeStr = codeStr;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getCodeStr() {
        return codeStr;
    }

    public static String getNameByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CodeRelationTypeEnum stateEnum : CodeRelationTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static Integer getCodeByName(String name) {
        for (CodeRelationTypeEnum stateEnum : CodeRelationTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

    public static String getCodeStrByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CodeRelationTypeEnum stateEnum : CodeRelationTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.codeStr;
            }
        }
        return null;
    }

    public static String getNameByCodeStr(String codeStr) {
        if (codeStr == null) {
            return null;
        }
        for (CodeRelationTypeEnum stateEnum : CodeRelationTypeEnum.values()) {
            if (stateEnum.codeStr.equals(codeStr)) {
                return stateEnum.name;
            }
        }
        return null;
    }

}
