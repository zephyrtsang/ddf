package com.yelink.dfscommon.constant.ams;

/**
 * @author zhuang
 * @description ams对外接口类型枚举
 * @Date 2023/2/17
 */
public enum AmsOpenApiEnum{
    // 销售订单
    SALE_ORDER_LIST_BY_CONDITION("saleOrder", "getList", "根据查询条件获取销售订单列表"),
    SALE_ORDER_DETAIL_BY_SALE_ORDER_ID("saleOrder", "getDetailBySaleOrderId", "根据销售订单id查询销售订单详情"),
    SALE_ORDER_DETAIL_BY_SALE_ORDER_NUMBER("saleOrder", "getDetailBySaleOrderNumber", "根据销售订单编号查询销售订单详情"),
    // 生产订单
    PRODUCT_ORDER_LIST_BY_CONDITION("productOrder", "getList", "通过查询条件获取生产订单信息"),
    PRODUCT_ORDER_DETAIL_BY_PRODUCT_ORDER_ID("productOrder", "getDetailByProductOrderId", "通过Id查询生产订单信息"),
    PRODUCT_ORDER_DETAIL_BY_PRODUCT_ORDER_NUMBER("productOrder", "getDetailByProductOrderNumber", "通过单号查询生产订单信息"),
    REPORT_REMARK_LIST_BY_PRODUCT_ORDER_NUMBER("productOrder", "getReportRemarkListByProductOrderNumber", "根据生产订单编号获取生产订单报工备注"),
    PRODUCT_ORDER_LIST_BY_PRODUCT_ORDER_NUMBERS("productOrder", "getListByProductOrderNumbers", "根据多个生产订单编号获取生产订单信息"),

    // 采购订单
    PURCHASE_LIST_BY_CONDITION("purchase", "getList", "根据查询条件查询采购订单列表"),
    PURCHASE_DETAIL_BY_PURCHASE_CODE("purchase", "getDetailByPurchaseCode", "根据采购单号查询采购订单详细信息"),
    // 生产订单用料清单
    PRODUCT_ORDER_MATERIAL_LIST_VO_BY_MATERIAL_LIST_CODE("productOrderMaterialList", "getList", "根据查询条件查询生产订单用料清单列表"),
    PRODUCT_ORDER_MATERIAL_LIST_PAGE_BY_CONDITION("productOrderMaterialList", "getDetailByMaterialListCode", "根据用料清单编号查询生产订单用料清单列表"),
    // 采购收货单
    PURCHASE_RECEIPT_LIST_BY_CONDITION("purchaseReceipt", "getList", "根据查询条件查询采购收货单列表"),
    PURCHASE_RECEIPT_DETAIL_BY_PURCHASE_RECEIPT_NUMBER("purchaseReceipt", "getDetailByPurchaseReceiptCode", "根据采购收货单号获取采购收货详情"),
    PURCHASE_RECEIPT_MATERIAL_TOTAL_STACK_AMOUNT("purchaseReceipt", "getMaterialTotalStackAmount", "获取采购收货单物料堆放数量"),
    // 采购需求单
    PURCHASE_REQUEST_LIST_BY_CONDITION("purchaseRequest", "getList", "根据条件查询采购需求单列表"),
    PURCHASE_REQUEST_DETAIL_BY_PURCHASE_REQUEST_ID("purchaseRequest", "getDetailByPurchaseRequestId", "根据采购需求id查询采购需求单详情"),
    PURCHASE_REQUEST_DETAIL_BY_PURCHASE_REQUEST_NUMBER("purchaseRequest", "getDetailByPurchaseRequestNumber", "根据采购需求单号查询采购需求单详情"),
    ORDER_NUMBER_LIST_BY_PURCHASE_REQUEST_NUMBER("purchaseRequest", "getOrderNumberListByPurchaseRequestNumber", "通过采购需求单查询关联的订单列表"),

    ;
    private String modelCode;

    private String interfaceCode;

    private String des;

    AmsOpenApiEnum(String modelCode, String interfaceCode, String des) {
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
