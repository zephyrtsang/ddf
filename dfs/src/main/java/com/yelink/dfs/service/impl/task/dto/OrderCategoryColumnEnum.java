package com.yelink.dfs.service.impl.task.dto;

import com.yelink.sdk.task.constant.OrderCategoryEnum;
import lombok.Getter;

/**
 * @author idea
 */
public enum OrderCategoryColumnEnum {
    /**
     *
     */
    SALE_ORDER(OrderCategoryEnum.SALE_ORDER, "saleOrder.detail"),
    DELIVERY_APPLICATION(OrderCategoryEnum.DELIVERY_APPLICATION, "deliveryApplication.detail"),
    SALE_RETURN_ORDER(OrderCategoryEnum.SALE_RETURN_ORDER, "saleReturn.detail"),
    PRODUCT_ORDER(OrderCategoryEnum.PRODUCT_ORDER, "productOrder.detail"),
    PRODUCT_MATERIALS_LIST(OrderCategoryEnum.PRODUCT_MATERIALS_LIST, "productOrderMaterialList.detail"),
    PURCHASE_REQUEST(OrderCategoryEnum.PURCHASE_REQUEST, "purchaseRequestOrder.detail"),
    PURCHASE_ORDER(OrderCategoryEnum.PURCHASE_ORDER, "purchaseOrder.detail"),
    PURCHASE_RECEIPT(OrderCategoryEnum.PURCHASE_RECEIPT, "purchaseReceiptOrder.detail"),
    RETURN_ORDER(OrderCategoryEnum.RETURN_ORDER, "purchaseReturn.detail"),
    SUBCONTRACT_ORDER(OrderCategoryEnum.SUBCONTRACT_ORDER, "subcontractOrder.detail"),
    WORK_ORDER(OrderCategoryEnum.WORK_ORDER, "workOrder.detail"),
    WORK_ORDER_MATERIAL_LIST(OrderCategoryEnum.WORK_ORDER_MATERIAL_LIST, "workOrderMaterialList.detail"),
    INSPECT_ORDER(OrderCategoryEnum.INSPECT_ORDER, null),
    SALES_ISSUE_DOC(OrderCategoryEnum.SALES_ISSUE_DOC, "salesIssueDoc.detail"),
    SALES_RETURN_RECEIPT_DOC(OrderCategoryEnum.SALES_RETURN_RECEIPT_DOC, null),
    WORK_ORDER_COMPLETE(OrderCategoryEnum.WORK_ORDER_COMPLETE, "workOrderComplete.detail"),
    OUTPUT_PICKING_PRODUCT(OrderCategoryEnum.OUTPUT_PICKING_PRODUCT, null),
    WORK_ORDER_SUPPLEMENT(OrderCategoryEnum.WORK_ORDER_SUPPLEMENT, null),
    APPLICATION_RETURN(OrderCategoryEnum.APPLICATION_RETURN, null),
    PURCHASE_IN(OrderCategoryEnum.PURCHASE_IN, null),
    PURCHASE_RETURN_OUT(OrderCategoryEnum.PURCHASE_RETURN_OUT, null),
    SUBCONTRACT_PRODUCT_OUTBOUND(OrderCategoryEnum.SUBCONTRACT_PRODUCT_OUTBOUND, null),
    SUBCONTRACT_SUPPLEMENTARY_FOOD(OrderCategoryEnum.SUBCONTRACT_SUPPLEMENTARY_FOOD, null),
    SUBCONTRACT_RETURN_RECEIPT(OrderCategoryEnum.SUBCONTRACT_RETURN_RECEIPT, null),
    TRANSFER_ORDER(OrderCategoryEnum.TRANSFER_ORDER, null),
    STOCK_OTHER_APP_FORM(OrderCategoryEnum.STOCK_OTHER_APP_FORM, null),

    ;

    @Getter
    private final OrderCategoryEnum category;
    @Getter

    private final String code;

    OrderCategoryColumnEnum(OrderCategoryEnum category, String code) {
        this.category = category;
        this.code = code;
    }

    public static OrderCategoryColumnEnum getByCategory(OrderCategoryEnum category) {
        for (OrderCategoryColumnEnum columnEnum : OrderCategoryColumnEnum.values()) {
            if (columnEnum.category.equals(category)) {
                return columnEnum;
            }
        }
        return null;
    }
}
