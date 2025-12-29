package com.yelink.dfscommon.constant.dfs.notice;


/**
 * @Description: 通知类型
 * 描述：类型中部分是发送到精致平台的，可以在精致的消息中看到推送的消息，
 * 另外一部分是发送websocket给前端接收捕获，捕获后是放在前端设置的位置里
 * @Author:
 * @Date: 2020/12/5
 */
public enum NoticeTypeEnum {

    /**
     * 父类型
     */
    ORDER_ADD_NOTICE("orderAddNotice", "单据新增通知"),
    ORDER_APPROVAL_NOTICE("orderApprovalNotice", "单据审批通知"),
    ORDER_STATE_CHANGE_NOTICE("orderStateChangeNotice", "单据状态变更通知"),
    TASK_INFO_NOTICE("taskInfoNotice", "任务消息通知"),
    UNUSUAL_INFO_NOTICE("unusualInfoNotice", "异常消息通知"),
    PRODUCT_CIRCULATION_NOTICE("productCirculationNotice", "生产流转通知"),
    PRODUCT_COLLABORATION_NOTICE("productCollaborationNotice", "生产协同通知"),
    QUALITY_INFO_NOTICE("qualityInfoNotice", "质量消息通知"),

    /**
     * 任务消息通知
     */
    DESIGN_NOTICE("designNotice", "设计消息通知"),
    /**
     * 生产流转通知
     */
    TAKE_MATERIAL_NOTICE("takeMaterial", "取料通知"),
    TAKE_MATERIAL_TIME_OUT_NOTICE("takeMaterialTimeOut", "取料超时通知"),
    SEND_MATERIAL_NOTICE("sendMaterial", "送料通知"),
    SEND_MATERIAL_TIME_OUT_NOTICE("sendMaterialTimeOut", "送料超时通知"),
    IQC_NOTICE("iqcNotice", "生产呼叫通知"),
    /**
     * 异常消息通知
     */
    ALARM_REPORT_NOTICE("alarmReportNotice", "告警异常上报通知"),
    ALARM_DEAL_NOTICE("alarmDealNotice", "告警异常处理通知"),
    RETURN_MESSAGE_NOTICE("returnMessageNotice", "退货消息通知"),
    PRODUCT_QUANTITY_LOWER_THAN_SALES_QUANTITY_NOTICE("productQuantityLowerThanSalesQuantityNotice", "生产数量低于销售数量通知"),
    PRODUCT_TIME_OUT_NOTICE("productTimeOut", "生产超时通知"),
    DEVICE_ALARM_NOTICE("deviceAlarmNotice", "设备告警通知"),
    PRODUCT_ALARM_NOTICE("productAlarmNotice", "生产告警通知"),
    SAFE_ALARM_NOTICE("safeAlarmNotice", "安全告警通知"),
    OTHER_ALARM_NOTICE("otherAlarmNotice", "其他告警通知"),
    /**
     * 质量消息通知
     */
    BAD_NEWS_NOTICE("badNewsNotice", "不良消息通知"),
    PRODUCT_PATROL_NOTICE("productPatrolNotice", "生产巡检通知"),
    FIRST_EFFECT_PATROL_NOTICE("firstEffectPatrolNotice", "首检单生效推送"),
    PROCESS_EFFECT_PATROL_NOTICE("processEffectPatrolNotice", "过程检单生效推送"),
    END_EFFECT_PATROL_NOTICE("endEffectPatrolNotice", "末检单生效推送"),
    DEFECT_NUM_THRESHOLD_NOTICE("defectNumThresholdNotice", "不良数量达到阈值通知"),
    DEFECT_RATE_THRESHOLD_NOTICE("defectRateThresholdNotice", "不良率达到阈值通知"),
    CONCRETE_DEFECT_NUM_THRESHOLD_NOTICE("concreteDefectNumThresholdNotice", "具体不良超数量阈值通知"),
    MANUAL_CONCRETE_DEFECT_NOTICE("manualConcreteDefectNotice", "手动具体不良通知"),
    BAD_INSPECTION__NOTICE("badInspectionNotice", "产品检验结果通知"),
    /**
     * 生产协同通知
     */
    LOCATION_MACHINE_NOTICE("locationMachineNotice", "工位机消息通知"),
    /**
     * 单据新增通知
     */
    ADD_SALE_ORDER_NOTICE("saleOrderAddNotice", "单据新增通知"),
    ADD_PRODUCT_ORDER_NOTICE("productOrderAddNotice", "单据新增通知"),
    ADD_OPERATION_ORDER_NOTICE("operationOrderAddNotice", "单据新增通知"),
    ADD_WORK_ORDER_NOTICE("workOrderAddNotice", "单据新增通知"),
    ADD_DELIVERY_APPLICATION_ORDER_NOTICE("deliveryApplicationOrderAddNotice", "新增销售出货单通知"),
    ADD_STOCK_DELIVERY_ORDER_NOTICE("stockDeliveryOrderAddNotice", "新增发货单通知"),
    ADD_PURCHASE_REQUEST_ORDER_NOTICE("purchaseRequestOrderAddNotice", "新增采购需求单通知"),
    ADD_PURCHASE_ORDER_NOTICE("purchaseOrderAddNotice", "新增采购订单通知"),
    ADD_PURCHASE_RECEIPT_ORDER_NOTICE("purchaseReceiptOrderAddNotice", "新增采购收料单通知"),
    ADD_SUBCONTRACT_ORDER_NOTICE("subcontractOrderAddNotice", "新增委外订单通知"),
    ADD_SUBCONTRACT_RECEIPT_ORDER_NOTICE("subcontractReceiptOrderAddNotice", "新增委外订单收料单通知"),
    ADD_SALES_OUT_NOTICE("addSalesOutNotice", "新增销售出库单通知"),
    ADD_PRODUCT_IN_ORDER_NOTICE("productInOrderAddNotice", "新增生产入库单通知"),
    ADD_PURCHASE_WAREHOUSING_NOTICE("purchaseWarehousingNotice", "新增采购入库单通知"),
    ADD_PURCHASE_RETURN_OUT_ORDER_NOTICE("purchaseReturnOutOrderAddNotice", "新增采购退料出库单通知"),
    ADD_SALES_RETURN_IN_ORDER_NOTICE("salesReturnInOrderAddNotice", "新增销售退货入库单通知"),
    ADD_INSPECTION_FORM_NOTICE("inspectionFormAddNotice", "单据新增通知"),

    /**
     * 单据审批通知
     */
    APPROVE_SALE_ORDER_NOTICE("saleOrderApprovalNotice", "审批销售订单通知"),
    APPROVE_PRODUCT_ORDER_NOTICE("productOrderApprovalNotice", "审批生产订单通知"),
    APPROVE_OPERATION_ORDER_NOTICE("operationOrderApprovalNotice", "审批作业工单通知"),
    APPROVE_WORK_ORDER_NOTICE("workOrderApprovalNotice", "单据审批通知"),
    APPROVE_DELIVERY_APPLICATION_ORDER_NOTICE("deliveryApplicationOrderApprovalNotice", "审批销售出货单通知"),
    APPROVE_STOCK_DELIVERY_ORDER_NOTICE("stockDeliveryOrderApprovalNotice", "审批发货单通知"),
    APPROVE_PURCHASE_REQUEST_ORDER_NOTICE("purchaseRequestOrderApprovalNotice", "审批采购需求单通知"),
    APPROVE_PURCHASE_ORDER_NOTICE("approvePurchaseOrderNotice", "单据审批通知"),
    APPROVE_PURCHASE_RECEIPT_ORDER_NOTICE("purchaseReceiptOrderApprovalNotice", "审批采购收料单通知"),
    APPROVE_SUBCONTRACT_ORDER_NOTICE("subcontractOrderApprovalNotice", "审批委外订单通知"),
    APPROVE_SUBCONTRACT_RECEIPT_ORDER_NOTICE("subcontractReceiptOrderApprovalNotice", "审批委外订单收料单通知"),
    APPROVE_PRODUCT_IN_ORDER_NOTICE("productInOrderApprovalNotice", "审批生产入库单通知"),
    APPROVE_PURCHASE_IN_ORDER_NOTICE("purchaseInOrderApprovalNotice", "审批采购入库单通知"),
    APPROVE_PURCHASE_RETURN_OUT_ORDER_NOTICE("purchaseReturnOutOrderApprovalNotice", "审批采购退料出库单通知"),
    APPROVE_SALE_OUT_ORDER_NOTICE("saleOutOrderApprovalNotice", "审批销售出库单通知"),
    APPROVE_SALES_RETURN_IN_ORDER_NOTICE("salesReturnInOrderApprovalNotice", "审批销售退货入库单通知"),
    APPROVE_CRAFT_NOTICE("craftApprovalNotice", "单据审批通知"),
    APPROVE_BOM_NOTICE("bomApprovalNotice", "单据审批通知"),
    APPROVE_MATERIAL_NOTICE("materialApprovalNotice", "单据审批通知"),

    /**
     * 单据状态变更通知
     */
    SALE_ORDER_STATE_CHANGE_NOTICE("saleOrderStateChangeNotice", "销售订单状态变更通知"),
    PRODUCT_ORDER_STATE_CHANGE_NOTICE("productOrderStateChangeNotice", "单据状态变更通知"),
    OPERATION_ORDER_STATE_CHANGE_NOTICE("operationOrderStateChangeNotice", "作业工单状态变更通知"),
    WORK_ORDER_STATE_CHANGE_NOTICE("workOrderStateChangeNotice", "单据状态变更通知"),
    DELIVERY_APPLICATION_ORDER_STATE_CHANGE_NOTICE("deliveryApplicationOrderStateChangeNotice", "销售出货单状态变更通知"),
    STOCK_DELIVERY_ORDER_STATE_CHANGE_NOTICE("stockDeliveryOrderStateChangeNotice", "发货单状态变更通知"),
    PURCHASE_REQUEST_ORDER_STATE_CHANGE_NOTICE("purchaseRequestOrderStateChangeNotice", "采购需求单状态变更通知"),
    PURCHASE_ORDER_STATE_CHANGE_NOTICE("purchaseOrderStateChangeNotice", "采购订单状态变更通知"),
    PURCHASE_RECEIPT_ORDER_STATE_CHANGE_NOTICE("purchaseReceiptOrderStateChangeNotice", "采购收料单状态变更通知"),
    SUBCONTRACT_ORDER_STATE_CHANGE_NOTICE("subcontractOrderStateChangeNotice", "委外订单状态变更通知"),
    SUBCONTRACT_RECEIPT_ORDER_STATE_CHANGE_NOTICE("subcontractReceiptOrderStateChangeNotice", "委外订单收料单状态变更通知"),
    PRODUCT_IN_ORDER_STATE_CHANGE_NOTICE("productInOrderStateChangeNotice", "生产入库单状态变更通知"),
    PURCHASE_WAREHOUSING_STATE_CHANGE_NOTICE("purchaseWarehousingStateChangeNotice", "采购入库单状态变更通知"),
    PURCHASE_RETURN_OUT_ORDER_STATE_CHANGE_NOTICE("purchaseReturnOutOrderStateChangeNotice", "采购退料出库单状态变更通知"),
    SALES_OUT_STATE_CHANGE_NOTICE("salesOutStateChangeNotice", "销售出库单状态变更通知"),
    SALES_RETURN_IN_ORDER_STATE_CHANGE_NOTICE("salesReturnInOrderStateChangeNotice", "销售退货入库单状态变更通知"),
    INSPECTION_FORM_STATE_CHANGE_NOTICE("inspectionFormStateChangeNotice", "单据状态变更通知"),
    INSPECT_PROCESS_CHANGE_NOTICE("inspectProcessChangeNotice", "检验阶段变更通知"),

    /**
     * 报表管理
     */
    MANAGE_REPORT_TASK_EXECUTION("manageReportTaskExecution", "报表管理-定时任务执行通知"),


    /**
     * 项目管理
     */
    TASK_ADD_NOTICE("taskAddNotice", "任务新增通知"),
    TASK_UPDATE_NOTICE("taskUpdateNotice", "任务修改通知"),
    TASK_TIME_NOTICE("taskTimeNotice", "任务到期通知"),

    /**
     * 物料管理
     */
    MATERIAL_APPENDIX_ADD_NOTICE("materialAppendixAddNotice", "物料附件上传通知"),
    MATERIAL_APPENDIX_DELETE_NOTICE("materialAppendixDeleteNotice", "物料附件删除通知"),

    /**
     * 工装
     */
    PROCESS_ASSEMBLY_EXPIRATION_NOTICE("processAssemblyExpirationNotice", "寿命到期通知"),
    ;

    private String code;
    private String name;

    NoticeTypeEnum(String code, String name) {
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
        for (NoticeTypeEnum stateEnum : NoticeTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static NoticeTypeEnum getByCode(String code) {
        for (NoticeTypeEnum stateEnum : NoticeTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum;
            }
        }
        return null;
    }
}
