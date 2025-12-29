package com.yelink.dfs.open.v1.workOrder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderDetailDTO {

    /**
     * 根据工单号查询所有详情
     * @param workOrderNumber
     */
    public WorkOrderDetailDTO(String workOrderNumber) {
        this.workOrderNumber = workOrderNumber;
        this.isShowRelateOrder = true;
        this.isShowMaterial = true;
        this.isShowWarehouseInfo = true;
        this.isShowFileInfo = true;
        this.isShowCraftProcedureInfo = true;
        this.isShowWorkCenterAndProductBasicUnitInfo = true;
        this.isShowAssociatedResourcesInfo = true;
        this.isShowPackageSchemeInfo = true;
        this.isShowPlanTheoryHourInfo = true;
        this.isShowProjectContractInfo = true;
        this.isShowMaintainInfo = true;
        this.isShowWorkOrderInvestCheckResultInfo = true;
        this.isShowBatchInfo = true;
        this.isShowWorkOrderPlanInfo = true;
        this.isShowDirectAccessInfo = false;
    }

    /**
     * 生产工单号
     */
    @Schema(description = "生产工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workOrderNumber;

    /**
     * 是否仅查询简单的信息（不包含关联的数据），如果需要查询其他关联数据，该字段需要为空或者否
     */
    @Schema(description = "是否仅查询简单的信息（不包含关联的数据），如果需要查询其他关联数据，该字段需要为空或者否")
    private Boolean isShowSimpleInfo;

    /**
     * 是否查询关联销售订单和生产订单
     */
    @Schema(description = "是否查询关联销售订单和生产订单（true则查出，false或者空则不查）")
    private Boolean isShowRelateOrder;

    /**
     * 是否查询关联物料信息
     */
    @Schema(description = "是否查询关联物料信息（true则查出，false或者空则不查）")
    private Boolean isShowMaterial;

    /**
     * 是否查询关联的库存相关数量信息（true则查出，false或者空则不查）
     *
     * @param
     * @return
     */
    @Schema(description = "是否查询关联的库存相关数量信息（true则查出，false或者空则不查）")
    private Boolean isShowWarehouseInfo;

    /**
     * 是否查询关联的附件信息（true则查出，false或者空则不查）
     */
    @Schema(description = "是否查询关联的附件信息（true则查出，false或者空则不查）")
    private Boolean isShowFileInfo;

    /**
     * 是否查询关联的工艺工序信息（不填/true，则不查出）
     */
    @Schema(description = "是否查询关联的工艺工序信息（true则查出，false或者空则不查）")
    private Boolean isShowCraftProcedureInfo;

    /**
     * 是否查询关联的工作中心及生产基本单元信息（不填/true，则不查出）
     */
    @Schema(description = "是否查询关联的工作中心及生产基本单元信息（true则查出，false或者空则不查）")
    private Boolean isShowWorkCenterAndProductBasicUnitInfo;

    /**
     * 是否查询生产基本单元投产记录（不填/true，则不查出）
     */
    @Schema(description = "是否查询生产基本单元投产记录（true则查出，false或者空则不查）")
    private Boolean isShowProductBasicUnitInvestRecordInfo;

    /**
     * 是否查询关联资源信息（不填/true，则不查出）
     */
    @Schema(description = "是否查询关联资源信息（true则查出，false或者空则不查）")
    private Boolean isShowAssociatedResourcesInfo;

    /**
     * 是否查询关联的包装方案信息（true则查出，false或者空则不查）
     */
    @Schema(description = "是否查询关联的包装方案信息（true则查出，false或者空则不查）")
    private Boolean isShowPackageSchemeInfo;

    /**
     * 是否查询关联的计划理论工时信息（true则查出，false或者空则不查）
     */
    @Schema(description = "是否查询关联的计划理论工时信息（true则查出，false或者空则不查）,注意：需要使用到工艺信息，isShowCraftProcedureInfo字段需要为true，否则计算不准确")
    private Boolean isShowPlanTheoryHourInfo;

    /**
     * 是否查询关联的项目合同信息（true则查出，false或者空则不查）
     */
    @Schema(description = "是否查询关联的项目合同信息（true则查出，false或者空则不查）")
    private Boolean isShowProjectContractInfo;

    /**
     * 是否查询关联的维修信息（true则查出，false或者空则不查）
     */
    @Schema(description = "是否查询关联的维修信息（true则查出，false或者空则不查）")
    private Boolean isShowMaintainInfo;

    /**
     * 是否查询投产检查结果信息（true则查出，false或者空则不查）
     */
    @Schema(description = "是否查询投产检查结果信息（true则查出，false或者空则不查）")
    private Boolean isShowWorkOrderInvestCheckResultInfo;

    /**
     * 是否查询批次相关信息（true则查出，false或者空则不查）
     */
    @Schema(description = "是否查询批次相关信息（true则查出，false或者空则不查）")
    private Boolean isShowBatchInfo;

    /**
     * 是否查询工单计划信息（true则查出，false或者空则不查）
     */
    @Schema(description = "是否查询工单计划信息（true则查出，false或者空则不查）")
    private Boolean isShowWorkOrderPlanInfo;

    /**
     * 是否查询直通信息（true则查出，false或者空则不查）
     */
    @Schema(description = "是否查询直通信息（true则查出，false或者空则不查）")
    private Boolean isShowDirectAccessInfo;

    /**
     * 是否查询下推标识信息列表（true则查出，false或者空则不查）
     */
    @Schema(description = "是否查询下推标识信息列表（true则查出，false或者空则不查）")
    private Boolean isShowPushDownIdentifierInfo;
}
