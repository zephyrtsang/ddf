package com.yelink.dfscommon.constant;

import org.apache.commons.lang3.StringUtils;

/**
 * @author zrq
 * @date 2025/8/05 17:56
 */
public enum PushDownIdentifierTypeEnum {
    // 销售订单、生产订单
    SALE_ORDER("saleOrder", "销售订单"),
    PRODUCT_ORDER("productOrder", "生产订单"),
    WORK_ORDER("workOrder", "生产工单"),
    WORK_ORDER_MATERIAL_LIST("workOrderMaterialList", "生产工单用料清单"),
    PRODUCT_ORDER_MATERIAL_LIST("productOrderMaterialList", "生产订单用料清单"),
    DELIVERY_APPLICATION("deliveryApplication", "出货申请单"),
    SALE_RETURN_ORDER("saleReturnOrder", "销售退货单"),
    PURCHASE_REQUEST("purchaseRequest", "采购需求单"),
    PURCHASE_ORDER("purchaseOrder", "采购订单"),
    PURCHASE_RECEIPT("purchaseReceipt", "采购收料单"),
    PURCHASE_RETURN("purchaseReturn", "采购退料单"),

    SUBCONTRACT_ORDER("subcontractOrder", "委外订单"),
    SUBCONTRACT_RECEIPT_ORDER("subcontractReceiptOrder", "委外收货单"),
    SUBCONTRACT_RETURN_ORDER("subcontractReturnOrder", "委外退货单"),
    SUBCONTRACT_DELIVERY_ORDER("subcontractDeliveryOrder", "委外发料单"),
    SUBCONTRACT_ORDER_MATERIAL("subcontractOrderMaterial", "委外订单用料清单"),

    SALES_RETURN_RECEIPT_DOC("salesReturnReceipt", "销售退货入库单"),
    SALES_INSPECT_ORDER("saleInspectOrder", "销售检验单"),
    SALES_ISSUE_DOC("salesIssueDoc", "销售出库单"),

    PURCHASE_IN("purchase", "采购入库单"),
    INCOMING_INSPECT_ORDER("incomingInspectOrder", "来料检验单"),
    INSPECT_ORDER("inspectOrder", "检验单"),
    PRODUCTION_IN("productionIn", "生产入库单"),
    PRODUCTION_INSPECT_ORDER("productionInspectOrder", "生产检验单"),

    ;

    private String typeCode;
    private String typeName;

    PushDownIdentifierTypeEnum(String typeCode, String typeName) {
        this.typeCode = typeCode;
        this.typeName = typeName;
    }

    public String getTypeCode() {
        return typeCode;
    }

    public String getTypeName() {
        return typeName;
    }


    public static String getNameByCode(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (PushDownIdentifierTypeEnum recoveryTypeEnum : PushDownIdentifierTypeEnum.values()) {
                if (recoveryTypeEnum.getTypeCode().equals(code)) {
                    return recoveryTypeEnum.getTypeName();
                }
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (PushDownIdentifierTypeEnum recoveryTypeEnum : PushDownIdentifierTypeEnum.values()) {
            if (recoveryTypeEnum.getTypeName().equals(name)) {
                return recoveryTypeEnum.getTypeCode();
            }
        }
        return null;
    }
}
