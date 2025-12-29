package com.yelink.dfscommon.constant.ams;

/**
 * @Author：zengzf
 * @Date：2025-06-24
 * @Description：wms
 */
public enum WmsOpenApiEnum {
    // 物料台账
    INVENTORY_LEDGER_LIST("inventoryLedger", "getList", "物料台账列表"),

    ;
    private String modelCode;

    private String interfaceCode;

    private String des;

    WmsOpenApiEnum(String modelCode, String interfaceCode, String des) {
        this.modelCode = modelCode;
        this.interfaceCode = interfaceCode;
        this.des = des;
    }

    public String getModelCode() {
        return modelCode;
    }

    public String getInterfaceCode() {
        return interfaceCode;
    }

    public String getDes() {
        return des;
    }

}
