package com.yelink.dfscommon.constant.dfs.rule;


import com.yelink.dfscommon.constant.wms.StockInputOrOutputTypeEnum;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 编码规则允许调用后不加1的 模块类型
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum NumberRuleTypeEnum {

    /**
     * 编码规则允许调用后不加1的 模块类型
     */
    FINISHED("finished", "生产批次号"),
    PRODUCT_BAR_CODE("productBarCode", "生产批次号"),
    PRODUCT_FLOW_CODE("productFlowCode", "生产流水码"),
    PRODUCT_ORDER_FLOW_CODE("orderProductCode", "订单流水码"),
    FINISHED_PRODUCT_CODE("finishedProductCode", "生产成品码"),
    PACKAGE_PRODUCT_CODE("packageProductCode", "包装成品码"),
    PACKAGE_CODE("packageCode", "包装码"),
    PURCHASE("purchase", "采购收货批次号"),
    PURCHASE_SINGLE_PRODUCT_CODE("purchaseSingleProductCode", "采购单品码"),
    SUBCONTRACTING_RECEIPT_BATCH("subcontractingReceiptBatch", "委外收货批次号"),
    OTHER_IN_STOCK_BATCH("otherInStockBatch", "其他入库批次号"),
    MATERIAL("material", "物料标签"),
    WORK_ORDER_NUMBER("workOrderNumber", "生产工单号"),
    PRODUCT_ORDER_NUMBER("productOrderNumber", "生产订单号"),
    SALE_ORDER_NUMBER("saleOrderNumber", "销售订单号"),
    CUSTOMER_CODE("customerCode", "客户编码"),
    SUPPLIER_CODE("supplierCode", "供应商编码"),
    PACKAGE_ORDER_NUMBER("packageOrderNumber", "包装工单编号"),
    BATTERY_CODE("batteryCode", "电池条码"),
    BOM("bom", "bom"),
    CRAFT("craft", "工艺"),
    DEFECT_CODE("defectCode", "不良代号"),
    MAINTAIN_CODE("maintainCode", "维修代号"),
    ;

    private String code;
    private String name;
    public static Map<String, String> map;

    NumberRuleTypeEnum(String code, String name) {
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
        for (NumberRuleTypeEnum stateEnum : NumberRuleTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static NumberRuleTypeEnum getByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (NumberRuleTypeEnum rateEnum : NumberRuleTypeEnum.values()) {
            if (code.equals(rateEnum.getCode())) {
                return rateEnum;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (NumberRuleTypeEnum stateEnum : NumberRuleTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

    static {
        map = new HashMap<>();
        map.put(NumberRuleTypeEnum.PURCHASE.getCode(), StockInputOrOutputTypeEnum.INPUT_PURCHASE.getTypeCode());
        map.put(NumberRuleTypeEnum.FINISHED.getCode(), StockInputOrOutputTypeEnum.INPUT_WORK_ORDER_COMPLETE.getTypeCode());
    }


}
