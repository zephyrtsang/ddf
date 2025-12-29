package com.yelink.dfscommon.constant.dfs.config;

/**
 * @author sunwu
 * @Date 2022/11/4 14:22
 */
public class OperationObjectConstant {
    // ----------下推配置-----------------
    /**
     * 销售订单
     */
    public static final String SALE_ORDER = "saleOrder";
    /**
     * 生产订单
     */
    public static final String PRODUCT_ORDER = "productOrder";
    /**
     * 生产订单用料清单
     */
    public static final String PRODUCT_MATERIALS_LIST = "productMaterialsList";
    /**
     * 委外订单
     */
    public static final String SUBCONTRACT_ORDER = "subcontractOrder";
    /**
     * 委外收货单
     */
    public static final String SUBCONTRACT_RECEIPT_ORDER = "subcontractReceiptOrder";
    /**
     * 委外用料清单
     */
    public static final String SUBCONTRACT_MATERIALS_LIST = "subcontractMaterialsList";
    /**
     * 委外入库单
     */
    public static final String SUBCONTRACT_IN = "subcontractIn";
    /**
     * 委外领料出库单
     */
    public static final String SUBCONTRACT_OUTPUT_PICKING = "subcontractOutputPicking";
    /**
     * 委外补料出库单
     */
    public static final String SUBCONTRACT_SUPPLEMENT = "subcontractSupplement";
    /**
     * 生产工单
     */
    public static final String WORK_ORDER = "workOrder";

    /**
     * 作业工单
     */
    public static final String OPERATION_ORDER = "operationOrder";
    /**
     * 采购需求
     */
    public static final String PURCHASE_REQUEST = "purchaseRequest";
    /**
     * 采购订单
     */
    public static final String PURCHASE_ORDER = "purchaseOrder";
    /**
     * 采购收货
     */
    public static final String PURCHASE_RECEIPT = "purchaseReceipt";
    /**
     * 采购入库单
     */
    public static final String PURCHASE_IN = "purchaseIn";
    /**
     * 采购退料申请单
     */
    public static final String PURCHASE_RETURN_APPLICATION = "purchaseReturnApplication";
    /**
     * 采购退料出库单
     */
    public static final String PURCHASE_RETURN_OUT = "purchaseReturnOut";
    /**
     * 调拨单
     */
    public static final String TRANSFER_ORDER = "transferOrder";
    /**
     * 生产补料出库
     */
    public static final String WORK_ORDER_SUPPLEMENT = "workOrderSupplement";
    /**
     * 生产退料入库单
     */
    public static final String PRODUCTION_RETURN_RECEIPT = "productionReturnReceipt";
    /**
     * 生产领料出库单
     */
    public static final String OUTPUT_PICKING_PRODUCT = "outputPickingProduct";
    /**
     * 出货申请
     */
    public static final String DELIVERY_APPLICATION = "deliveryApplication";
    /**
     * 领料申请
     */
    public static final String TAKE_OUT_APPLICATION = "takeOutApplication";
    /**
     * 来料检验单
     */
    public static final String SUPPLIER_BOM = "supplierBom";
    /**
     * 生产入库单
     */
    public static final String PRODUCTION_IN = "productionIn";
    /**
     * 生产出入库
     */
    public static final String PRODUCT_STOCK_IN_AND_OUT = "productStockInAndOut";
    /**
     * 采购出入库
     */
    public static final String REQUEST_STOCK_IN_AND_OUT = "requestStockInAndOut";

    /**
     * 销售出入库 单据
     */
    public static final String SALE_IN_AND_OUT = "saleInAndOut";

    //仓库权限
    /**
     * 仓库-出入库单据仓管组权限配置
     */
    public static final String WAREHOUSE_BILL_PERMISSION = "warehouseBillPermission";
    /**
     * 仓库-物料台账权限配置
     */
    public static final String ACCOUNT_PERMISSION = "accountPermission";
    /**
     * 仓库-物料批次权限配置
     */
    public static final String BATCH_PERMISSION = "batchPermission";

    /**
     * 生产订单-生产订单状态变更配置
     */
    public static final String PRODUCT_ORDER_STATE_AUTO_FINISH = "productOrderStateAutoFinish";

}
