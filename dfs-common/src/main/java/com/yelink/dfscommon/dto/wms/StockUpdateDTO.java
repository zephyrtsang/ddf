package com.yelink.dfscommon.dto.wms;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @description: 出入库新增实体类DTO
 * @author: Chensn
 * @time: 2022/12/01
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "出入库编辑实体类DTO")
public class StockUpdateDTO {

    /**
     * 主键
     */
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer id;

    /**
     * 出入库单号
     */
    @Schema(description = "出入库单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String orderNumber;

    /**
     * 仓库id
     */
    @Schema(description = "仓库id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer warehouseId;

    /**
     * 仓库编号
     */
    @Schema(description = "仓库编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String warehouseCode;

    /**
     * 出入库类型
     */
    @Schema(description = "出入库类型(purchase-采购入库\n" +
            "saleReturn-销售退库\n" +
            "workOrderComplete-生产入库\n" +
            "applicationReturn-生产退料入库\n" +
            "developReturn-其它入库\n" +
            "subcontractProductReceipt -委外订单入库单\n" +
            "subcontractReturnReceipt-委外退料入库单\n" +
            "stockSaleReturn-销售退货入库\n" +
            "transferReceipt-调拨入库\n" +
            "delivery-交付出库\n" +
            "workOrderTakeOut-生产领料出库\n" +
            "workOrderSupplement-生产补料出库\n" +
            "purchaseReturn-采购退料出库\n" +
            "directSale-销售直接出库\n" +
            "developTakeOut-其它出库\n" +
            "subcontractSupplyOutbound-委外超耗/补料出库单\n" +
            "subcontractProductOutbound-委外领料出库单\n" +
            "stockSaleOut-销售出库单\n" +
            "transferIssue-调拨出库", requiredMode = Schema.RequiredMode.REQUIRED)
    private String inOrOutType;
    /**
     * 申请人
     */
    @Schema(description = "申请人", requiredMode = Schema.RequiredMode.REQUIRED)
    private String applyPerson;

    /**
     * 申请人联系方式
     */
    @Schema(description = "申请人联系方式", requiredMode = Schema.RequiredMode.REQUIRED)
    private String personPhone;

    /**
     * 仓管员
     */
    @Schema(description = "仓管员", requiredMode = Schema.RequiredMode.REQUIRED)
    private String warehouseManager;

    /**
     * 仓管员联系方式
     */
    @Schema(description = "仓管员联系方式", requiredMode = Schema.RequiredMode.REQUIRED)
    private String managerPhone;

    /**
     * 库单状态;0-创建 1-发放 2-完成 3-关闭 4-取消
     */
    @Schema(description = "库单状态;0-创建 1-发放 2-完成 3-关闭 4-取消")
    private Integer state;


    /**
     * 状态为生效时变更完成才会走扣减库存逻辑
     */
    @Schema(description = "小程序完成状态使用")
    private Integer stateChange;


    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 计划出入库时间
     */
    @Schema(description = "计划出入库时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planTime;

    /**
     * 实际出入库时间
     */
    @Schema(description = "实际出入库时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String updateBy;

    /**
     * 单号创建时间
     */
    @Schema(description = "单号创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 状态名称
     */
    @Schema(description = "库单状态名称")
    private String stateName;


    /**
     * 出入库类型名称
     */
    @Schema(description = "出入库类型名称")
    private String inOrOutTypeName;

    /**
     * 关联单据
     */
    @Schema(description = "关联单据")
    private String relateOrders;


    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    //@NotBlank(message = "关联单据类型不能为空")
    private String relateType;

    /**
     * 关联单据类型名称
     */
    @Schema(description = "关联单据类型名称")
    private String relateTypeName;

    /**
     * 物料明细
     */
    @Schema(description = "物料明细")
    List<StockMaterialDetailDTO> materialDetails;

    /**
     * 仓库名称
     */
    @Schema(description = "仓库名称")
    private String warehouseName;

    /**
     * 申请人姓名
     */
    @Schema(description = "申请人姓名")
    private String applyPersonName;

    /**
     * 仓管员姓名
     */
    @Schema(description = "仓管员姓名")
    private String warehouseManagerName;


    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    private String actualApproverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;


    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    private Double planAmount;

    /**
     * 实际数量
     */
    @Schema(description = "实际数量")
    private Double actualAmount;


    /**
     * 出入库类型 子类型
     */
    @Schema(description = "出入库类型 子类型")
    private String subInOrOutType;

    @Schema(description = "业务单元编码")
    private String businessUnitCode;

    @Schema(description = "业务单元名称")
    private String businessUnitName;

}
