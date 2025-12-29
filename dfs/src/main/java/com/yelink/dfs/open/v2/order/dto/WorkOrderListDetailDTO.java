package com.yelink.dfs.open.v2.order.dto;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;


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
public class WorkOrderListDetailDTO {

    /**
     * 生产工单号
     */
    @Schema(description = "生产工单列表")
    private List<WorkOrderEntity> workOrderEntities;

    private List<String> queryAddition = new ArrayList<>();

    @Schema(description = "是否查询关联物料信息")
    private Boolean isShowMaterial;

    @Schema(description = "是否查询关联的库存相关数量信息")
    private Boolean isShowWarehouseInfo;

    @Schema(description = "是否查询关联的附件信息")
    private Boolean isShowFileInfo;

    @Schema(description = "是否查询关联的工艺工序信息")
    private Boolean isShowCraftProcedureInfo;

    @Schema(description = "是否查询关联的工作中心及生产基本单元信息")
    private Boolean isShowWorkCenterAndProductBasicUnitInfo;

    @Schema(description = "是否查询生产基本单元投产记录")
    private Boolean isShowProductBasicUnitInvestRecordInfo;

    @Schema(description = "是否查询下推标识信息列表")
    private Boolean isShowPushDownIdentifierInfo;

    @Schema(description = "是否查询关联资源信息")
    private Boolean isShowAssociatedResourcesInfo;

    @Schema(description = "是否查询关联的包装方案信息")
    private Boolean isShowPackageSchemeInfo;

    @Schema(description = "是否查询关联的计划理论工时信息")
    private Boolean isShowPlanTheoryHourInfo;

    @Schema(description = "是否查询关联的项目合同信息")
    private Boolean isShowProjectContractInfo;

    @Schema(description = "是否查询关联的维修信息")
    private Boolean isShowMaintainInfo;

    @Schema(description = "是否查询投产检查结果信息")
    private Boolean isShowWorkOrderInvestCheckResultInfo;

    @Schema(description = "是否查询批次相关信息")
    private Boolean isShowBatchInfo;

    @Schema(description = "是否查询工单计划信息")
    private Boolean isShowWorkOrderPlanInfo;

    @Schema(description = "是否查询直通信息")
    private Boolean isShowDirectAccessInfo;

    @Schema(description = "是否查询关联销售订单和生产订单（true则查出，false或者空则不查）")
    private Boolean isShowRelateOrder;

    @Schema(description = "是否查询相关数量的总和")
    private Boolean isShowQuantitySumInfo;

    @Schema(description = "是否查询报工次数")
    private Boolean isShowReportLineCount;

    @Schema(description = "是否查询批次")
    private Boolean isShowReportLineBarCodeCount;

}
