package com.yelink.dfscommon.constant.dfs.code;

import java.util.ArrayList;
import java.util.List;

/**
 * @author yangyang
 * @Description 流水码类型
 * @Date 2022/3/31 18:58
 */
public enum ProductFlowCodeTypeEnum {
    /**
     * 类型编码及描述
     */
    PRODUCT_FLOW_CODE(1, "生产流水码", "productFlowCode", 1, "生产工单"),
    FINISHED_PRODUCT_CODE(2, "生产成品码", "finishedProductCode", 1, "生产工单"),
    PURCHASE_PRODUCT_CODE(3, "采购单品码", "purchaseSingleProductCode", 4, "采购订单"),
    ORDER_PRODUCT_CODE(4, "订单流水码", "orderProductCode", 2, "生产订单"),
    //    MATERIAL(5, "物料标签", "material"),
    PACKAGE_PRODUCT_CODE(6, "包装成品码", "packageProductCode", 1, "包装工单"),
    FINISHED(7, "生产批次号", "finished", 1, "生产工单"),
    PRODUCT_BAR_CODE(8,"订单批次","productBarCode",2, "生产订单"),
    PURCHASE(9, "采购收货批次号", "purchase", 7, "采购收料单"),
    SUBCONTRACTING_RECEIPT_BATCH(11, "委外收货批次号", "subcontractingReceiptBatch", 5, "委外收货单"),
    OTHER_IN_STOCK_BATCH(12, "其他入库批次号", "otherInStockBatch", null, "其他入库号"),
    PACKAGE_CODE(13, "包装码", "packageCode", 6, "包装工单"),
    PACKAGE_BAR_CODE(14, "包装批次", "packageBarCode", 6, "包装工单"),
    DEFECT_CODE(15, "不良追溯码", "defectCode", 1, "生产工单"),
    ;

    private Integer code;
    private String name;
    private String type;
    private Integer relationType;
    private String relatedOrderNumberType;

    ProductFlowCodeTypeEnum(int code, String name, String type, Integer relationType,  String relatedOrderNumberType) {
        this.code = code;
        this.name = name;
        this.type = type;
        this.relationType = relationType;
        this.relatedOrderNumberType = relatedOrderNumberType;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public Integer getRelationType() {
        return relationType;
    }

    public String getRelatedOrderNumberType() {
        return relatedOrderNumberType;
    }


    public static String getNameByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ProductFlowCodeTypeEnum stateEnum : ProductFlowCodeTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static Integer getCodeByName(String name) {
        for (ProductFlowCodeTypeEnum stateEnum : ProductFlowCodeTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

    public static String getTypeByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ProductFlowCodeTypeEnum stateEnum : ProductFlowCodeTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.type;
            }
        }
        return null;
    }

    public static String getRelatedOrderNumberTypeByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ProductFlowCodeTypeEnum stateEnum : ProductFlowCodeTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.relatedOrderNumberType;
            }
        }
        return null;
    }

    public static Integer getCodeByType(String type) {
        if (type == null) {
            return null;
        }
        for (ProductFlowCodeTypeEnum stateEnum : ProductFlowCodeTypeEnum.values()) {
            if (stateEnum.type.equals(type)) {
                return stateEnum.code;
            }
        }
        return null;
    }

    public static Integer getRelationTypeByType(String type) {
        if (type == null) {
            return null;
        }
        for (ProductFlowCodeTypeEnum stateEnum : ProductFlowCodeTypeEnum.values()) {
            if (stateEnum.type.equals(type)) {
                return stateEnum.relationType;
            }
        }
        return null;
    }

    public static Integer getRelationTypeByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ProductFlowCodeTypeEnum stateEnum : ProductFlowCodeTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.relationType;
            }
        }
        return null;
    }

    /**
     * 获取批次类型
     * @return
     */
    public static List<Integer> getBarCodeType() {
        List<Integer> list = new ArrayList<>();
        list.add(FINISHED.getCode());
        list.add(PRODUCT_BAR_CODE.getCode());
        list.add(PURCHASE.getCode());
        list.add(SUBCONTRACTING_RECEIPT_BATCH.getCode());
        list.add(OTHER_IN_STOCK_BATCH.getCode());
        list.add(PACKAGE_BAR_CODE.getCode());
        return list;
    }
}
