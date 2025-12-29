package com.yelink.dfscommon.common.excel;

/**
 * @description:
 * @author: shuang
 * @time: 2023/7/4
 */
public enum BusinessCodeEnum {


    /**
     * 流水码记录导出记录
     */
    PRODUCT_FLOW_CODE_RECORD("过站记录数据导出"),

    /**
     * 流水码导出记录
     */
    PRODUCT_FLOW_CODE("物料条码数据导出"),
    /**
     * 物料标识数据关联关系导出
     */
    PRODUCT_FLOW_RELEVANCE_CODE("物料标识数据关联关系导出"),
    /**
     * 生产工单导出记录
     */
    WORK_ORDER_RECORD("生产工单数据导出"),

    /**
     * 工艺导出记录
     */
    CRAFT_EXPORT_RECORD("工艺数据导出"),

    /**
     * 作业工单导出记录
     */
    ASSIGNMENT_ORDER_RECORD("作业工单数据导出"),

    /**
     * 报表管理导出记录
     */
    MANAGE_REPORT("报表管理数据导出"),

    /**
     * 物料导出
     */
    MATERIAL_REPORT("物料数据导出"),

    /**
     * BOM基本信息数据导出记录
     */
    BOM_SIMPLE_RECORD("BOM基本信息数据导出"),
    /**
     * BOM详细信息数据导出记录
     */
    BOM_DETAIL_RECORD("BOM详细信息数据导出"),

    /**
     * 多级BOM基本信息数据导出记录
     */
    MULTI_BOM_SIMPLE_RECORD("多级BOM基本信息数据导出"),
    /**
     * 多级BOM详细信息数据导出记录
     */
    MULTI_BOM_DETAIL_RECORD("多级BOM详细信息数据导出"),
    /**
     * BOM基础信息+替代关系数据导出
     */
    BOM_DETAIL_AND_REPLACE_MATERIAL_RECORD("BOM详细信息+替代关系数据导出"),
    /**
     * 多级BOM基础信息+替代关系数据导出
     */
    MULTI_BOM_DETAIL_AND_REPLACE_MATERIAL_RECORD("多级BOM详细信息+替代关系数据导出"),
    /**
     * 工艺基本信息数据导出记录
     */
    CRAFT_SIMPLE_RECORD("工艺基本信息数据导出"),
    CRAFT_TEMP_SIMPLE_RECORD("默认工艺基本信息数据导出"),

    /**
     * 操作日志导出记录（旧版）
     */
    OPERATION_LOG_RECORD("操作日志导出"),

    /**
     * 操作日志导出记录（新版 v2.0）
     */
    OP_LOG_EXPORT("操作日志导出"),

    /**
     * 设备导出记录
     */
    DEVICE_EXPORT_REPORT("设备导出"),
    /**
     * 生产日报_导出
     */
    DAILY_PRODUCTION_REPORT("生产日报_导出"),
    /**
     * 生产周报_导出
     */
    WEEK_PRODUCTION_REPORT("生产周报_导出"),
    /**
     * 生产月报_导出
     */
    MONTH_PRODUCTION_REPORT("生产月报_导出"),

    SALARY_DETAIL_REPORT("工资看板_工资明细_导出"),
    SALARY_SUM_USER_REPORT("工资汇总_人员维度_导出"),
    SALARY_SUM_WORK_CENTER_REPORT("工资汇总_工作中心维度_导出"),

    CODE_RECORD_DETAIL_REPORT("单品过站明细表_导出"),


    SALE_ORDER_DETAIL("当前订单明细_导出"),

    SALE_ORDER_STATISTICS_TOTAL_MATERIAL("销售订单汇总-按产品_导出"),

    SALE_ORDER_STATISTICS_TOTAL_SALESMEN_CUSTOMER("销售订单汇总-按销售员和客户_导出"),

    SALE_ORDER_STATISTICS_TOTAL_CUSTOMER("销售订单汇总-按客户_导出"),

    WORK_ORDER_STATISTICS_TOTAL_MATERIAL("生产工单汇总-按产品_导出"),

    WORK_ORDER_STATISTICS_TOTAL_UNIT_MATERIAL("生产工单汇总-按生产单元+产品_导出"),

    WORK_ORDER_STATISTICS_TOTAL_CENTER_MATERIAL("生产工单汇总-按工作中心+产品_导出"),

    MANAGE_REPORT_SALE_ORDER_PROGRESS("订单进度_导出"),

    MANAGE_REPORT_SALE_ORDER_QUALITY_TRACE("订单质量追踪-导出"),
    REPORTER_RECORD("生产工单报工明细-导出"),
    WORK_ORDER_EFFICIENCY("生产工单绩效明细-导出"),
    PRODUCT_ORDER_PROCEDURE_PROGRESS("工序进度明细表_导出"),
    WORK_ORDER_INPUT_OUTPUT_DETAIL("投入产出明细表_导出"),
    PROCEDURE_INSPECT_RECORD("工序检验记录_导出"),

    /**
     * 生产工单明细
     */
    WORK_ORDER_DETAIL("生产工单明细-导出"),
    /**
     * 生产工单状态总览
     */
    WORK_ORDER_OVERVIEW("生产工单状态总览-导出"),
    /**
     * 质量看板-不良项分布
     */
    DEFECT_DISTRIBUTION("不良项分布-导出"),
    /**
     * 设备运行记录
     */
    DEVICE_RUN_RECORD("设备运行记录-导出"),

    WORK_ORDER_STATE_RESUME("生产工单状态履历-导出"),

    QUALITY_INSPECTION_REWORK( "质检返工导出"),
    /**
     * 用户角色权限数据导出
     */
    ROLE_PERMISSIONS("用户角色权限数据导出"),

    WORK_ORDER_MATERIAL_LIST_EXPORT("生产工单用料清单导出"),
    WORK_SCHEDULE_PRODUCT_LIST("工单排程列表导出"),

    /**
     * 电芯导出记录
     */
    BATTERY("电池数据导出"),

    /**
     * 上料记录
     */
    FEED_RECORD("上料记录导出"),

    /**
     * 质检总览记录
     */
    DEFECT_RECORD_SUM("质检总览记录导出"),

    /**
     * 质检明细记录
     */
    DEFECT_RECORD_DETAIL("质检明细记录导出"),

    /**
     * 销售出货记录
     */
    DELIVERY_APPLICATION_REPORT("销售出货记录导出"),

    /**
     * 扫码报工记录
     */
    CODE_REPORT_LIST("扫码报工记录导出"),


    ;

    private final String codeName;

    BusinessCodeEnum(String codeName) {
        this.codeName = codeName;
    }

    public String getCodeName() {
        return codeName;
    }
}
