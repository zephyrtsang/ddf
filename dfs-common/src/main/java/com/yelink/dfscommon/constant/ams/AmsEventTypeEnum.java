package com.yelink.dfscommon.constant.ams;

import com.yelink.dfscommon.provider.constant.KafkaMessageTypeInterface;

/**
 * @author zhuang
 * @description ams事件类型枚举
 * @Date 2023/2/17
 */
public enum AmsEventTypeEnum implements KafkaMessageTypeInterface {

    /**
     * 回填数量到ams单据
     */
    BACK_FILL_QUANTITY("saleOrder", "backFillQuantity", "刷新销售订单的排产数量、生产数量、不合格数量&&生产订单的排产数量"),
    BACK_APPLIED_SHIPMENT_QUANTITY("saleOrder", "backAppliedShipmentQuantity", "刷新销售出货单数量到销售订单"),
    BACK_SHIPMENT_QUANTITY("saleOrder", "backShipmentQuantity", "刷新出货数量到销售订单"),
    BACK_OUT_STOCK_AND_RETURN_QUANTITY("saleOrder", "backOutStockAndReturnQuantity", "刷新出库数量、退货数量到销售订单"),
    BACK_SUBCONTRACT_RECEIPT_QUANTITY("subcontractReceipt", "backSubcontractReceiptQuantity", "回填数量到委外订单收货单"),
    BACK_SUBCONTRACT_MATERIAL_DETAIL_QUANTITY("subcontractMaterialList", "backSubcontractMaterialDetailQuantity", "回填数量到委外订单用料清单"),

    /**
     * 推送ams数据相关事件
     * ( 除了需要更新ams单据的数据，否则获取数据不需要在此添加枚举，应该使用aksk，通过http方式调用)
     * ( 除了需要更新ams单据的数据，否则获取数据不需要在此添加枚举，应该使用aksk，通过http方式调用)
     * ( 除了需要更新ams单据的数据，否则获取数据不需要在此添加枚举，应该使用aksk，通过http方式调用)
     */
    // 生产订单
    PRODUCT_ORDER_VO_BY_CONDITION("productOrder", "getProductOrderDtoByCondition", "通过查询条件查询生产订单列表"),
    PRODUCT_ORDER_VO_BY_PRODUCT_ORDER_NUMBER("productOrder", "getProductOrderDtoByProductOrderNumber", "通过生产订单编号获取生产订单对象"),
    PRODUCT_ORDER_START_TIME_UPDATE("productOrder", "productOrderStartTimeUpdate", "更改生产订单实际开始时间"),
    PRODUCT_ORDER_MATERIAL_SCHEDULING_STATUS_UPDATE("productOrder", "productOrderMaterialSchedulingStatusUpdate", "更改生产订单物料排程状态"),
    UPDATE_PRODUCT_ORDER_MATERIAL("productOrder", "updateProductOrderMaterial", "更新生产订单物料"),
    AUTO_CHANGE_PRODUCT_ORDER_STATE("productOrder", "autoChangeProductOrderState", "自动变更生产订单状态（生效->完成）"),
    PRODUCT_ORDER_PROCESS_CAL("productOrder", "calProductOrderProcess", "计算生产订单进度、完成率"),
    PRODUCT_ORDER_PROCEDURE_PROCESS_CAL("productOrder", "calProductOrderProcedureProcess", "计算生产订单工序进度"),
    WRITE_BACK_CHANGE_PRODUCT_ORDER_STATE("productOrder", "changeProductOrderState", "反写生产订单状态"),

    // 采购订单
    PURCHASE_VO_BY_PURCHASE_CODE("purchase", "getPurchaseVoByPurchaseCode", "根据采购单号查询采购订单详细信息"),
    PURCHASE_PAGE_BY_CONDITION("purchase", "getPurchasePageByCondition", "根据查询条件查询采购订单列表"),
    BACK_QUALIFIED_QUANTITY("purchase", "backQualifiedQuantity", "回填检验合格数量、检验不合格数量到采购订单物料"),
    // 采购收货单
    PURCHASE_RECEIPT_DTO_BY_RECEIPT_NUMBER("purchaseReceipt", "getPurchaseReceiptDtoByReceiptNumber", "根据采购收货单号获取采购收货详情"),
    PURCHASE_RECEIPT_DTO_BY_PURCHASE_NUMBER("purchaseReceipt", "getPurchaseReceiptDtoByPurchaseNumber", "根据采购订单号获取采购收货详情"),
    PURCHASE_RECEIPT_PAGE_BY_CONDITION("purchaseReceipt", "getPurchaseReceiptPageByCondition", "根据查询条件查询采购收货单列表"),
    ADD_PURCHASE_RECEIPT("purchaseReceipt", "addPurchaseReceipt", "新增采购收货单"),
    UPDATE_PURCHASE_RECEIPT("purchaseReceipt", "updatePurchaseReceipt", "更新采购收货单"),
    BATCH_UPDATE_PURCHASE_RECEIPT("purchaseReceipt", "batchUpdatePurchaseReceipt", "批量更新采购收货单"),
    BATCH_UPDATE_PURCHASE_RECEIPT_MATERIAL("purchaseReceipt", "batchUpdatePurchaseReceiptMaterial", "批量更新采购收货单物料"),
    EXAMINE_APPROVE_PURCHASE_RECEIPT_MATERIAL("purchaseReceipt", "examineApprovePurchaseReceiptMaterial", "审批采购收货单"),
    MATERIAL_TOTAL_STACK_AMOUNT("purchaseReceipt", "getMaterialTotalStackAmount", "获取采购收货单物料堆放数量"),
    BACK_RECEIPT_QUALIFIED_QUANTITY("purchaseReceipt", "backReceiptQualifiedQuantity", "回填检验合格数量、检验不合格数量到采购收货单物料"),

    // 生产订单用料清单
    PRODUCT_ORDER_MATERIAL_LIST_PAGE_BY_CONDITION("productOrderMaterialList", "getProductOrderMaterialListPageByCondition", "根据查询条件查询生产订单用料清单列表"),
    LIST_MATERIAL_LISTS_BY_ORDER_NUMBER("productOrderMaterialList", "listMaterialListsByOrderNumber", "通过生产订单编号查询对应的用料清单"),
    PRODUCT_ORDER_MATERIAL_LIST_VO_BY_MATERIAL_LIST_CODE("productOrderMaterialList", "getProductOrderMaterialListVoByMaterialListCode", "根据用料清单编号查询生产订单用料清单列表"),
    UPDATE_MATERIAL_ACTUAL_QUANTITY("productOrderMaterialList", "updateMaterialActualQuantity", "更新用料清单实际数量"),
    UPDATE_PRODUCT_ORDER_MATERIAL_LIST_ACTUAL_QUANTITY("productOrderMaterialList", "updateProductOrderMaterialListActualQuantity", "刷新生产订单用料清单实际用量"),
    UPDATE_PRODUCT_ORDER_MATERIAL_LIST_SUPPLEMENT_QUANTITY("productOrderMaterialList", "updateProductOrderMaterialListSupplementQuantity", "刷新生产订单用料清单累计领补数量"),
    UPDATE_PRODUCT_ORDER_MATERIAL_LIST_RETURN_QUANTITY("productOrderMaterialList", "updateProductOrderMaterialListReturnQuantity", "刷新生产订单用料清单累计退料数量"),
    // 采购退料申请单,
    PURCHASE_RETURN_PAGE_BY_CONDITION("purchaseReturnApplication", "getPurchaseReturnPageByCondition", "根据条件查询采购退料申请单信息"),
    PURCHASE_RETURN_VO_BY_PURCHASE_RETURN_NUMBER("purchaseReturnApplication", "getPurchaseReturnVoByPurchaseReturnNumber", "根据采购退料申请单号查询采购退料申请单信息"),
    // 销售订单
    SALE_ORDER_MATERIAL_BY_ID("saleOrder", "getSaleOrderMaterialById", "根据销售订单物料行id获取销售订单物料"),
    SALE_ORDER_MATERIAL_BY_SALE_ORDER_NUMBER("saleOrder", "getSaleOrderMaterialBySaleOrderNumber", "根据销售订单编号获取销售订单物料"),
    SALE_ORDER_PAGE_BY_CONDITION("saleOrder", "getSaleOrderPageByCondition", "根据条件获取销售订单列表"),
    SALE_ORDER_LIST_BY_SALE_ORDER_NUMBER("saleOrder", "getSaleOrderVoBySaleOrderNumber", "根据销售订单编号查询销售订单详情"),
    SALE_ORDER_LIST_BY_SALE_ORDER_IDS("saleOrder", "getSaleOrderVoBySaleOrderIds", "根据销售订单ids查询销售订单列表"),
    WRITE_BACK_CHANGE_SALE_ORDER_STATE("saleOrder", "changeSaleOrderState", "反写销售订单状态"),
    BATCH_UPDATE_SALE_ORDER_MATERIAL("saleOrder", "batchUpdateSaleOrderMaterial", "批量更新销售订单物料"),
    SYN_SALE_ORDER("saleOrder", "synSaleOrder", "处理同步过来的销售订单信息"),
    /**
     * 仓库数量回显到ams单据
     */
    WAREHOUSE_WRITE_BACK_QUANTITY("stateChange", "finishWriteBack", "仓库数据回写"),
    BACK_DELIVERY_APPLICATION_QUANTITY("deliveryApplication", "backOutStockAndReturnQuantity", "刷新出库数量、退货数量到销售出货单（即出货申请单）"),


    ;
    private String modelCode;

    private String typeCode;

    private String des;

    AmsEventTypeEnum(String modelCode, String typeCode, String des) {
        this.modelCode = modelCode;
        this.typeCode = typeCode;
        this.des = des;
    }

    @Override
    public String getModelCode() {
        return modelCode;
    }

    @Override
    public String getTypeCode() {
        return typeCode;
    }

    @Override
    public String getDes() {
        return des;
    }

}
