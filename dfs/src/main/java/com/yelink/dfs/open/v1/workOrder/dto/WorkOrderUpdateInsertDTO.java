package com.yelink.dfs.open.v1.workOrder.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.open.v2.order.dto.WorkOrderBasicUnitRelationUpdateDTO;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/7/30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderUpdateInsertDTO {

    /**
     * 工单号
     */
    @Schema(description = "工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workOrderNumber;

    /**
     * 工单名称
     */
    @Schema(description = "工单名称")
    private String workOrderName;

    /**
     * 开始时间
     */
    @Schema(description = "计划开始时间,新增必填")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
//    @NotNull(message = "开始时间不能为空")
    private Date startDate;

    /**
     * 截止时间
     */
    @Schema(description = "计划截止时间,新增必填")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
//    @NotNull(message = "截止时间不能为空")
    private Date endDate;

    /**
     * 实际开始时间
     */
    @Schema(description = "实际开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualStartDate;

    /**
     * 实际结束时间
     */
    @Schema(description = "实际结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualEndDate;

    /**
     * 状态
     * 1-创建、2-发放、3-投入、4-挂起、5-完成、6-关闭、7-取消
     */
    @Schema(description = "状态 1-创建、2-发放、3-投入、4-挂起、5-完成、6-关闭、7-取消")
    private Integer state;

    /**
     * 派工状态
     */
    @Schema(description = "派工状态 toBeAssigned-待派工、assigned-已派工")
    private String assignmentState;

    /**
     * 产线编号
     */
    @Schema(description = "产线编号")
    private String lineCode;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量,新增必填")
//    @NotNull(message = "计划数量不能为空")
    @UnitFormatColumn
    private Double planQuantity;

    /**
     * 计划批数
     */
    @Schema(description = "计划批数")
    private Double plannedBatches;

    /**
     * 每批计划数
     */
    @Schema(description = "每批计划数")
    @UnitFormatColumn
    private Double plansPerBatch;

    /**
     * 实际批数
     */
    @Schema(description = "实际批数")
    private Double actualBatches;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号,新增必填")
//    @NotNull(message = "物料编号不能为空")
    @UnitColumn
    private String materialCode;

    /**
     * 不合格量
     */
    @Schema(description = "不合格量")
    @UnitFormatColumn
    private Double unqualified;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 理论工作时长
     */
    @Schema(description = "理论工作时长")
    private Double theoreticalWorkingHours;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型，系统内置 1-正常工单 2-返回工单,dfs3.13版本支持自定义单据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String orderType;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateDate;

    /**
     * 有效工时
     */
    @Schema(description = "有效工时")
    private Double effectiveHours;

    /**
     * 计划员账号
     */
    @Schema(description = "计划员账号")
    private String magName;

    /**
     * 已完成数量
     */
    @Schema(description = "已完成数量")
    @UnitFormatColumn
    private Double finishCount;

    /**
     * 投入数量
     */
    @Schema(description = "投入数量")
    @UnitFormatColumn
    private Double inputTotal;

    /**
     * 工单接收人（工单完成时通知人员账号，逗号隔开）
     */
    @Schema(description = "工单接收人（工单完成时通知人员账号，逗号隔开）")
    private String noticeUsername;

    /**
     * 优先级
     */
    @Schema(description = "优先级 正常、优先、加急、特急")
    private String priority;

    /**
     * 客户编号
     */
    @Schema(description = "客户编号")
    private String customerCode;

    /**
     * 计划交付时间/计划开始生产时间
     */
    @Schema(description = "计划交付时间/计划开始生产时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date handOverDate;

    /**
     * 订单号，用逗号隔开
     */
    @Schema(description = "订单号")
    private String productOrderNumber;

    /**
     * 关联的生产订单物料行号
     */
    @Schema(description = "关联的生产订单物料行号")
    private Integer relatedProductOrderMaterialLineNumber;

    /**
     * 销售订单号，用逗号隔开
     */
    @Schema(description = "销售订单号")
    private String saleOrderNumber;

    /**
     * 关联的销售订单物料行号
     */
    @Schema(description = "关联的销售订单物料行号")
    private Integer relatedSaleOrderMaterialLineNumber;

    /**
     * 包装数
     */
    @Schema(description = "包装数")
    private Double packageQuantity;

    /**
     * 报工系数
     */
    @Schema(description = "报工系数")
    private Double coefficient;

    /**
     * 是否备料
     */
    @Schema(description = "是否备料")
    private Boolean prepared;

    /**
     * 是否发料
     */
    @Schema(description = "是否发料")
    private Boolean assigned;

    /**
     * erp关联单据编号
     */
    @Schema(description = "erp关联单据编号")
    private String erpDocumentCode;

    /**
     * 是否下发
     */
    @Schema(description = "是否下发")
    private Boolean issue;

    /**
     * 计量重量(工单物料计划数量记录计算用)
     */
    @Schema(description = "计量重量(工单物料计划数量记录计算用)")
    private Double measurementQuantity;

    /**
     * 计量单位(工单物料计划数量记录计算用)
     */
    @Schema(description = "计量单位(工单物料计划数量记录计算用)")
    private String measurementUnit;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;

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
     * 工艺编号
     */
    @Schema(description = "工艺编号,需要绑定工艺工序时需要必填")
    private String craftCode;

    /**
     * 绑定的工艺工序列表
     */
    @Schema(description = "绑定的工艺工序列表")
    private List<CraftProcedureEntityUpsertDTO> craftProcedureEntities;

    /**
     * 产前状态
     */
    @Schema(description = "产前状态")
    private Boolean prenatalStatus;

    /**
     * 工作中心编码
     */
    @Schema(description = "工作中心编码,新增必填")
//    @NotBlank(message = "工作中心编码不能为空")
    private String workCenterCode;

    /**
     * 已领料数
     */
    @Schema(description = "已领料数")
    @UnitFormatColumn
    private Double pickingQuantity;

    /**
     * 已入库数
     */
    @Schema(description = "已入库数")
    @UnitFormatColumn
    private Double inventoryQuantity;

    /**
     * 供应商code
     */
    @Schema(description = "供应商code")
    private String supplierCode;

    /**
     * 数据导入时间
     */
    @Schema(description = "数据导入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date importTime;

    /**
     * 班组编号
     */
    @Schema(description = "班组编号")
    private String teamCode;

    /**
     * 设备编码
     */
    @Schema(description = "设备编码")
    private String deviceCode;

    /**
     * 工单关联的生产基本单元列表
     */
    @Schema(description = "工单关联的生产基本单元列表，如果填了productBasicUnits，优先以productBasicUnits为准，设备/班组/产线编码会被覆盖")
    private List<WorkOrderBasicUnitRelationUpdateDTO> productBasicUnits;

    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料编码")
    private String customerMaterialCode;

    /**
     * 工单关联班组编码
     */
    @Schema(description = "工单关联班组编码")
    private List<String> relevanceTeamCodes;

    /**
     * 工单关联设备编码
     */
    @Schema(description = "工单关联设备编码")
    private List<String> relevanceDeviceCodes;

    /**
     * 工单关联制造单元编码
     */
    @Schema(description = "工单关联制造单元编码")
    private List<String> relevanceLineCodes;


    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码")
    private String packageSchemeCode;

    /**
     * 是否通过对外接口插入/更新
     * 某些字段接口需要提供更新，但是不能影响系统原本的业务
     */
    private Boolean operateByApi = true;

    /**
     * 工单拓展字段1
     */
    @Schema(description = "工单拓展字段1")
    private String workOrderExtendFieldOne;
    /**
     * 工单拓展字段2
     */
    @Schema(description = "工单拓展字段2")
    private String workOrderExtendFieldTwo;
    /**
     * 工单拓展字段3
     */
    @Schema(description = "工单拓展字段3")
    private String workOrderExtendFieldThree;
    /**
     * 工单拓展字段4
     */
    @Schema(description = "工单拓展字段4")
    private String workOrderExtendFieldFour;
    /**
     * 工单拓展字段5
     */
    @Schema(description = "工单拓展字段5")
    private String workOrderExtendFieldFive;

    /**
     * 工单拓展字段6
     */
    @Schema(description = "工单拓展字段6")
    private String workOrderExtendFieldSix;
    /**
     * 工单拓展字段7
     */
    @Schema(description = "工单拓展字段7")
    private String workOrderExtendFieldSeven;
    /**
     * 工单拓展字段8
     */
    @Schema(description = "工单拓展字段8")
    private String workOrderExtendFieldEight;
    /**
     * 工单拓展字段9
     */
    @Schema(description = "工单拓展字段9")
    private String workOrderExtendFieldNine;
    /**
     * 工单拓展字段10
     */
    @Schema(description = "工单拓展字段10")
    private String workOrderExtendFieldTen;
    /**
     * 工单物料拓展字段1
     */
    @Schema(description = "工单物料拓展字段1")
    private String workOrderMaterialExtendFieldOne;
    /**
     * 工单物料拓展字段2
     */
    @Schema(description = "工单物料拓展字段2")
    private String workOrderMaterialExtendFieldTwo;
    /**
     * 工单物料拓展字段3
     */
    @Schema(description = "工单物料拓展字段3")
    private String workOrderMaterialExtendFieldThree;
    /**
     * 工单物料拓展字段4
     */
    @Schema(description = "工单物料拓展字段4")
    private String workOrderMaterialExtendFieldFour;
    /**
     * 工单物料拓展字段5
     */
    @Schema(description = "工单物料拓展字段5")
    private String workOrderMaterialExtendFieldFive;
    /**
     * 工单物料拓展字段6
     */
    @Schema(description = "工单物料拓展字段6")
    private String workOrderMaterialExtendFieldSix;
    /**
     * 工单物料拓展字段7
     */
    @Schema(description = "工单物料拓展字段7")
    private String workOrderMaterialExtendFieldSeven;
    /**
     * 工单物料拓展字段8
     */
    @Schema(description = "工单物料拓展字段8")
    private String workOrderMaterialExtendFieldEight;
    /**
     * 工单物料拓展字段9
     */
    @Schema(description = "工单物料拓展字段9")
    private String workOrderMaterialExtendFieldNine;
    /**
     * 工单物料拓展字段10
     */
    @Schema(description = "工单物料拓展字段10")
    private String workOrderMaterialExtendFieldTen;

    /**
     * 业务主体编码
     */
    @Schema(description = "业务主体编码")
    private String businessUnitCode;
    /**
     * 业务主体名称
     */
    @Schema(description = "业务主体名称")
    private String businessUnitName;

    /**
     * 投产检查结果（true--通过  false--不通过  null--空）
     */
    @Schema(description = "投产检查结果（true--通过  false--不通过  null--空）")
    private Boolean investCheckResult;

    /**
     * 是否更新关联订单数据
     */
    @Schema(description = "存在工单时，是否更新关联订单数据，默认为更新")
    private Boolean isUpdateRelateOrder = true;

    /**
     * 存在工单时，是否更新工单关联资源
     */
    @Schema(description = "存在工单时，是否更新工单关联资源，默认为更新")
    private Boolean isUpdateRelevanceResource = true;

}


