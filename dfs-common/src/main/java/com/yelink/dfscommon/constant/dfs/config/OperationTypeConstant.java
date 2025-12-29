package com.yelink.dfscommon.constant.dfs.config;

/**
 * @author sunwu
 * @Date 2022/9/21 12:02
 */
public class OperationTypeConstant {
    // ---下推配置---
    // ----- 下推方式, 同 PushDownTypeEnum ------
    /**
     * 跳转新页面方式(标识)
     */
    public static final String JUMP_PAGE = "jumpPage";
    /**
     * 出入库单据-销售直接出库(标识)
     */
    public static final String JUMP_PAGE_OUTPUT_DIRECT_SALE = "jumpPageDirectSale";
    /**
     * 出入库单据-销售退库(标识)
     */
    public static final String JUMP_PAGE_INPUT_SALE_RETURN = "jumpPageSaleReturn";
    /**
     * 出入库单据-工单领取物料(标识)
     */
    public static final String JUMP_PAGE_OUTPUT_WORK_ORDER_TAKE_OUT = "jumpPageWorkOrderTakeOut";
    /**
     * 出入库单据-工单补领物料(标识)
     */
    public static final String JUMP_PAGE_OUTPUT_WORK_ORDER_SUPPLEMENT = "jumpPageWorkOrderSupplement";
    /**
     * 出入库单据-工单退物料(标识)
     */
    public static final String JUMP_PAGE_INPUT_WORK_ORDER_RETURN = "jumpPageApplicationReturn";
    /**
     * 出入库单据-工单成品入库(标识)
     * 生产入库单
     */
    public static final String JUMP_PAGE_INPUT_WORK_ORDER_COMPLETE = "jumpPageWorkOrderComplete";
    /**
     * 销售出入库-销售出库单(标识)
     */
    public static final String JUMP_PAGE_SALE_OUT = "jumpPageSaleOut";
    /**
     * 销售出入库-销售退货入库单(标识)
     * 销售退料入库单
     */
    public static final String JUMP_PAGE_SALES_RETURN_RECEIPT = "jumpPageSalesReturnReceipt";
    /**
     * 按bom下推
     */
    public static final String BOM = "bom";
    /**
     * 合单下推
     */
    public static final String MERGE_ORDER = "mergeOrder";
    /**
     * 按bom合单下推
     */
    public static final String BOM_MERGE_ORDER = "bomMergeOrder";
    /**
     * 按工艺路线下推
     */
    public static final String CRAFT_ROUTE = "craftRoute";
    /**
     * 按工艺路线合单下推
     */
    public static final String CRAFT_ROUTE_MERGE_ORDER = "craftRouteMergeOrder";

    /**
     * 小程序license配置
     */
    public static final String APPLETS_LICENSE = "appletsLicense";

    /**
     * 列表配置
     */
    public static final String LIST_CONFIG = "listConfig";

    /**
     * 权限配置
     */
    public static final String JURISDICTION_CONFIG = "jurisdictionConfig";

    /**
     * 报工完成数校验配置
     */
    public static final String VERIFICATION_REPORT_QUANTITY = "verificationReportQuantity";

    /**
     * 报工多选操作员配置
     */
    public static final String MULTIPLE_OPERATOR_CONFIGURATION = "multipleOperatorConfiguration";

    /**
     * 报工投入数配置
     */
    public static final String REPORT_INPUT_TOTAL_CONFIGURATION = "reportInputTotalConfiguration";

    /**
     * 展示配置
     */
    public static final String ENABLE_CONFIG = "enableConfig";

    /**
     * 采购需求单-是否允许采购数量大于需求数量
     */
    public static final String ENABLE_PURCHASE_DEMAND_QUANTITY_CONFIG = "enablePurchaseDemandQuantityConfig";

    /**
     * 生产订单物料清单-是否启用智能推荐配置
     */
    public static final String ENABLE_PRODUCT_ORDER_MATERIAL_LIST_SMART_CONFIG = "enableProductOrderMaterialListSmartConfig";

    /**
     * 生产工单派工配置
     */
    public static final String ASSIGNMENT = "assignment";

}
