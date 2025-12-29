package com.yelink.dfscommon.constant.dfs.barcode;


import com.yelink.dfscommon.constant.wms.StockInputOrOutputTypeEnum;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 批次类型枚举
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum BarCodeTypeEnum {

    /**
     * 类型编码及描述
     */
    FINISHED("finished", "生产批次", "生产工单"),
    PURCHASE("purchase", "采购收货批次", "采购收料单"),
    PRODUCT_BAR_CODE("productBarCode","订单批次", "生产订单"),
    SUBCONTRACTING_RECEIPT_BATCH("subcontractingReceiptBatch", "委外收货批次", "委外收料单"),
    INSPECT_BAR_CODE("inspectBarCode","检验单批次", "检验单"),
    OTHER_IN_STOCK_BATCH("otherInStockBatch", "其他入库批次", "其他入库单"),
    PACKAGE_BAR_CODE("packageBarCode","包装批次", "包装工单"),
    SALE_RETURN_BAR_CODE("saleReturnBarCode","销售退货批次", "销售退货单"),
    ;

    private String code;
    private String name;
    private String relatedOrderNumberType;
    public static Map<String, String> map;

    BarCodeTypeEnum(String code, String name, String relatedOrderNumberType) {
        this.code = code;
        this.name = name;
        this.relatedOrderNumberType = relatedOrderNumberType;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getRelatedOrderNumberType() {
        return relatedOrderNumberType;
    }

    public static String getNameByCode(String code) {
        if (code == null) {
            return null;
        }
        for (BarCodeTypeEnum stateEnum : BarCodeTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static BarCodeTypeEnum getByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (BarCodeTypeEnum rateEnum : BarCodeTypeEnum.values()) {
            if (code.equals(rateEnum.getCode())) {
                return rateEnum;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (BarCodeTypeEnum stateEnum : BarCodeTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

    public static String getRelatedOrderNumberTypeByCode(String code) {
        for (BarCodeTypeEnum stateEnum : BarCodeTypeEnum.values()) {
            if (code.equals(stateEnum.code)) {
                return stateEnum.relatedOrderNumberType;
            }
        }
        return null;
    }

    static {
        map = new HashMap<>();
        map.put(BarCodeTypeEnum.PURCHASE.getCode(), StockInputOrOutputTypeEnum.INPUT_PURCHASE.getTypeCode());
        map.put(BarCodeTypeEnum.FINISHED.getCode(), StockInputOrOutputTypeEnum.INPUT_WORK_ORDER_COMPLETE.getTypeCode());
    }


}
