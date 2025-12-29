package com.yelink.dfscommon.vo.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 工单简化VO - 仅包含数据库实际存在的字段
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderSimpleVO {

    /**
     * 工单id
     */
    @Schema(description = "工单id")
    @TableId(value = "work_order_id", type = IdType.AUTO)
    private Integer workOrderId;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 工单名称
     */
    @Schema(description = "工单名称")
    @TableField(value = "work_order_name")
    private String workOrderName;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    @TableField(value = "start_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startDate;

    /**
     * 截止时间
     */
    @Schema(description = "截止时间")
    @TableField(value = "end_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;

    /**
     * 实际开始时间
     */
    @Schema(description = "实际开始时间")
    @TableField(value = "actual_start_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualStartDate;

    /**
     * 实际结束时间
     */
    @Schema(description = "实际结束时间")
    @TableField(value = "actual_end_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualEndDate;

    /**
     * 状态
     * 1-创建、2-发放、3-投入、4-挂起、5-完成、6-关闭、7-取消
     */
    @Schema(description = "状态 1-创建、2-发放、3-投入、4-挂起、5-完成、6-关闭、7-取消")
    @TableField(value = "state")
    private Integer state;

    /**
     * 派工状态
     */
    @Schema(description = "派工状态")
    @TableField(value = "assignment_state")
    private String assignmentState;

    /**
     * 存在项目合同 0 不存在 1 存在
     */
    @Schema(description = "存在项目合同 0 不存在 1 存在")
    @TableField(value = "project_contract")
    private Boolean projectContract;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    @TableField(value = "line_name")
    private String lineName;

    /**
     * 产线id
     */
    @Schema(description = "产线id")
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    @TableField(value = "plan_quantity")
    private Double planQuantity;

    /**
     * 计划批数
     */
    @Schema(description = "计划批数")
    @TableField(value = "planned_batches")
    private Double plannedBatches;

    /**
     * 每批计划数
     */
    @Schema(description = "每批计划数")
    @TableField(value = "plans_per_batch")
    private Double plansPerBatch;

    /**
     * 实际批数
     */
    @Schema(description = "实际批数")
    @TableField(value = "actual_batches")
    private Double actualBatches;

    /**
     * 关联销售订单的物料行ID
     */
    @Schema(description = "关联销售订单的物料行ID")
    @TableField(value = "relate_order_material_id")
    private Integer relateOrderMaterialId;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 不合格量
     */
    @Schema(description = "不合格量")
    @TableField(value = "unqualified")
    private Double unqualified;

    /**
     * 关联的父工单
     */
    @Schema(description = "关联的父工单")
    @TableField(value = "pnumber")
    private String pnumber;

    /**
     * 是否有父工单 1是 0否
     */
    @Schema(description = "是否有父工单 1是 0否")
    @TableField(value = "is_pid")
    private Boolean isPid;

    /**
     * 子工单顺序
     */
    @Schema(description = "子工单顺序")
    @TableField(value = "id_sequence")
    private String idSequence;

    /**
     * 进度（完成率）
     */
    @Schema(description = "进度（完成率）")
    @TableField(value = "progress")
    private Double progress;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 物料当前库存
     */
    @Schema(description = "物料当前库存")
    @TableField(value = "current_inventory")
    private Double currentInventory;

    /**
     * 物料是否齐套
     */
    @Schema(description = "物料是否齐套")
    @TableField(value = "material_is_complete")
    private Boolean materialIsComplete;

    /**
     * 物料齐套数量
     */
    @Schema(description = "物料齐套数量")
    @TableField(value = "material_complete_num")
    private Double materialCompleteNum;

    /**
     * 物料欠套数量
     */
    @Schema(description = "物料欠套数量")
    @TableField(value = "material_owe_num")
    private Double materialOweNum;

    /**
     * 理论工作时长
     */
    @Schema(description = "理论工作时长")
    @TableField(value = "theoretical_working_hours")
    private Double theoreticalWorkingHours;

    /**
     * 类型（该类型用于指标）
     */
    @Schema(description = "类型（该类型用于指标）")
    @TableField(value = "type")
    private String type;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型")
    @TableField(value = "business_type")
    private String businessType;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    @TableField(value = "order_type")
    private String orderType;

    /**
     * CreateBy
     */
    @Schema(description = "CreateBy")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * CreateDate
     */
    @Schema(description = "CreateDate")
    @TableField(value = "create_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateDate;

    /**
     * 有效工时
     */
    @Schema(description = "有效工时")
    @TableField(value = "effective_hours")
    private Double effectiveHours;

    /**
     * 计划员真实姓名
     */
    @Schema(description = "计划员真实姓名")
    @TableField(value = "mag_nickname")
    private String magNickname;

    /**
     * 计划员手机号
     */
    @Schema(description = "计划员手机号")
    @TableField(value = "mag_phone")
    private String magPhone;

    /**
     * 计划员账号
     */
    @Schema(description = "计划员账号")
    @TableField(value = "mag_name")
    private String magName;

    /**
     * 已完成数量
     */
    @Schema(description = "已完成数量")
    @TableField(value = "finish_count")
    private Double finishCount;

    /**
     * 投入数量
     */
    @Schema(description = "投入数量")
    @TableField(value = "input_total")
    private Double inputTotal;

    /**
     * 工单接收人（工单完成时通知人员账号，逗号隔开）
     */
    @Schema(description = "工单接收人（工单完成时通知人员账号，逗号隔开）")
    @TableField(value = "notice_username")
    private String noticeUsername;

    /**
     * 优先级
     */
    @Schema(description = "优先级")
    @TableField(value = "priority")
    private String priority;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    @TableField(value = "customer_name")
    private String customerName;

    /**
     * 客户编号
     */
    @Schema(description = "客户编号")
    @TableField(value = "customer_code")
    private String customerCode;

    /**
     * 订单号，用逗号隔开
     */
    @Schema(description = "订单号，用逗号隔开")
    @TableField(value = "product_order_number")
    private String productOrderNumber;

    /**
     * 销售订单号，用逗号隔开
     */
    @Schema(description = "销售订单号，用逗号隔开")
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    /**
     * 包装数
     */
    @Schema(description = "包装数")
    @TableField(value = "package_quantity")
    private Double packageQuantity;

    /**
     * 报工系数
     */
    @Schema(description = "报工系数")
    @TableField(value = "coefficient")
    private Double coefficient;

    /**
     * 是否备料
     */
    @Schema(description = "是否备料")
    @TableField(value = "prepared")
    private Boolean prepared;

    /**
     * 是否发料
     */
    @Schema(description = "是否发料")
    @TableField(value = "assigned")
    private Boolean assigned;

    /**
     * erp关联单据编号
     */
    @Schema(description = "erp关联单据编号")
    @TableField(value = "erp_document_code")
    private String erpDocumentCode;

    /**
     * 是否下发
     */
    @Schema(description = "是否下发")
    @TableField(value = "issue")
    private Boolean issue;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    @TableField(value = "approver")
    private String approver;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @TableField(value = "actual_approver")
    private String actualApprover;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @TableField(value = "approval_status")
    private Integer approvalStatus;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    @TableField(value = "approval_suggestion")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 工艺Id
     */
    @Schema(description = "工艺Id")
    @TableField(value = "craft_id")
    private Integer craftId;

    /**
     * 工艺编号
     */
    @Schema(description = "工艺编号")
    @TableField(value = "craft_code")
    private String craftCode;

    /**
     * 产前状态
     */
    @Schema(description = "产前状态")
    @TableField(value = "prenatal_status")
    private Boolean prenatalStatus;

    /**
     * 计划工时
     */
    @Schema(description = "计划工时")
    @TableField(value = "planned_working_hours")
    private Double plannedWorkingHours;

    /**
     * 实际工时
     */
    @Schema(description = "实际工时")
    @TableField(value = "actual_working_hours")
    private Double actualWorkingHours;

    /**
     * 工单执行
     */
    @Schema(description = "工单执行")
    @TableField(value = "execution_status")
    private String executionStatus;

    /**
     * 时差
     */
    @Schema(description = "时差")
    @TableField(value = "time_difference")
    private Double timeDifference;

    /**
     * 排产数量
     */
    @Schema(description = "排产数量")
    @TableField(value = "product_count")
    private Double productCount;

    /**
     * 待排数量
     */
    @Schema(description = "待排数量")
    @TableField(value = "pendent_quantity")
    private Double pendentQuantity;

    /**
     * 流转数量
     */
    @Schema(description = "流转数量")
    @TableField(value = "in_stock_count")
    private Double inStockCount;

    /**
     * 工作中心ID
     */
    @Schema(description = "工作中心ID")
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    @TableField(value = "work_center_name")
    private String workCenterName;

    /**
     * 工作中心type
     */
    @Schema(description = "工作中心type")
    @TableField(value = "work_center_type")
    private String workCenterType;

    /**
     * 已领料数
     */
    @Schema(description = "已领料数")
    @TableField(value = "picking_quantity")
    private Double pickingQuantity;

    /**
     * 已入库数
     */
    @Schema(description = "已入库数")
    @TableField(value = "inventory_quantity")
    private Double inventoryQuantity;

    /**
     * 供应商code
     */
    @Schema(description = "供应商code")
    @TableField(value = "supplier_code")
    private String supplierCode;

    /**
     * 有效工时=报工数量/标准产能
     */
    @Schema(description = "有效工时=报工数量/标准产能")
    @TableField(value = "effective_working_hour")
    private Double effectiveWorkingHour;

    /**
     * 计数器累计参考值
     */
    @Schema(description = "计数器累计参考值")
    @TableField(value = "auto_count")
    private Double autoCount;

    /**
     * 流转时长
     */
    @Schema(description = "流转时长")
    @TableField(value = "circulation_duration")
    private Double circulationDuration;

    /**
     * 数据导入时间
     */
    @Schema(description = "数据导入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "import_time")
    private Date importTime;

    /**
     * 状态变更时间
     */
    @Schema(description = "状态变更时间")
    @TableField(value = "state_change_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date stateChangeTime;

    /**
     * 排产状态(0-不可排,1-待排产,2-已排产)
     */
    @Schema(description = "排产状态(0-不可排,1-待排产,2-已排产)")
    @TableField(value = "plan_state")
    private Integer planState;

    /**
     * 排程顺序
     */
    @Schema(description = "排程顺序")
    @TableField(value = "scheduling_sequence")
    private Integer schedulingSequence;

    /**
     * 排程状态
     */
    @Schema(description = "排程状态")
    @TableField(value = "scheduling_state")
    private Integer schedulingState;

    /**
     * 排程数量
     */
    @Schema(description = "排程数量")
    @TableField(value = "scheduling_count")
    private Double schedulingCount;

    /**
     * 流转状态(0-不可流转,1-可流转,2-流转超时,3-已流转)
     */
    @Schema(description = "流转状态(0-不可流转,1-可流转,2-流转超时,3-已流转)")
    @TableField(value = "circulation_state")
    private Integer circulationState;

    /**
     * 班组ID
     */
    @Schema(description = "班组ID")
    @TableField(value = "team_id")
    private Integer teamId;

    /**
     * 设备ID
     */
    @Schema(description = "设备ID")
    @TableField(value = "device_id")
    private Integer deviceId;

    /**
     * 生产基本单元id
     */
    @Schema(description = "生产基本单元id")
    @TableField(value = "production_basic_unit_id")
    private Integer productionBasicUnitId;

    /**
     * 隔离ID(工作中心ID+“-”+生产基本单元id)
     */
    @Schema(description = "隔离ID(工作中心ID+“-”+生产基本单元id)")
    @TableField(value = "isolation_id")
    private String isolationId;

    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料编码")
    @TableField(value = "customer_material_code")
    private String customerMaterialCode;

    /**
     * 客户物料名称
     */
    @Schema(description = "客户物料名称")
    @TableField(value = "customer_material_name")
    private String customerMaterialName;

    /**
     * 客户物料规格
     */
    @Schema(description = "客户物料规格")
    @TableField(value = "customer_specification")
    private String customerSpecification;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码")
    @TableField(value = "package_scheme_code")
    private String packageSchemeCode;

    /**
     * 生产订单按工艺路线下推次数
     */
    @Schema(description = "生产订单按工艺路线下推次数")
    @TableField(value = "push_times")
    private Integer pushTimes;

    /**
     * 是否已打印
     */
    @Schema(description = "是否已打印")
    @TableField(value = "is_print")
    private Boolean isPrint;

    /**
     * 领料状态名称
     */
    @Schema(description = "领料状态名称")
    @TableField(value = "picking_state_name")
    private String pickingStateName;

    /**
     * 上料防错类型
     */
    @Schema(description = "上料防错类型")
    @TableField(value = "material_check_type")
    private String materialCheckType;

    /**
     * 上料防错是否支持替代料，0否1是
     */
    @Schema(description = "上料防错是否支持替代料，0否1是")
    @TableField(value = "material_check_replace")
    private Boolean materialCheckReplace;

    /**
     * 工单扩展字段1
     */
    @Schema(description = "工单扩展字段1")
    @TableField(value = "work_order_extend_field_one")
    private String workOrderExtendFieldOne;

    /**
     * 工单扩展字段2
     */
    @Schema(description = "工单扩展字段2")
    @TableField(value = "work_order_extend_field_two")
    private String workOrderExtendFieldTwo;

    /**
     * 工单扩展字段3
     */
    @Schema(description = "工单扩展字段3")
    @TableField(value = "work_order_extend_field_three")
    private String workOrderExtendFieldThree;

    /**
     * 工单扩展字段4
     */
    @Schema(description = "工单扩展字段4")
    @TableField(value = "work_order_extend_field_four")
    private String workOrderExtendFieldFour;

    /**
     * 工单扩展字段5
     */
    @Schema(description = "工单扩展字段5")
    @TableField(value = "work_order_extend_field_five")
    private String workOrderExtendFieldFive;

    /**
     * 工单扩展字段6
     */
    @Schema(description = "工单扩展字段6")
    @TableField(value = "work_order_extend_field_six")
    private String workOrderExtendFieldSix;

    /**
     * 工单扩展字段7
     */
    @Schema(description = "工单扩展字段7")
    @TableField(value = "work_order_extend_field_seven")
    private String workOrderExtendFieldSeven;

    /**
     * 工单扩展字段8
     */
    @Schema(description = "工单扩展字段8")
    @TableField(value = "work_order_extend_field_eight")
    private String workOrderExtendFieldEight;

    /**
     * 工单扩展字段9
     */
    @Schema(description = "工单扩展字段9")
    @TableField(value = "work_order_extend_field_nine")
    private String workOrderExtendFieldNine;

    /**
     * 工单扩展字段10
     */
    @Schema(description = "工单扩展字段10")
    @TableField(value = "work_order_extend_field_ten")
    private String workOrderExtendFieldTen;

    /**
     * 工单物料扩展字段1
     */
    @Schema(description = "工单物料扩展字段1")
    @TableField(value = "work_order_material_extend_field_one")
    private String workOrderMaterialExtendFieldOne;

    /**
     * 工单物料扩展字段2
     */
    @Schema(description = "工单物料扩展字段2")
    @TableField(value = "work_order_material_extend_field_two")
    private String workOrderMaterialExtendFieldTwo;

    /**
     * 工单物料扩展字段3
     */
    @Schema(description = "工单物料扩展字段3")
    @TableField(value = "work_order_material_extend_field_three")
    private String workOrderMaterialExtendFieldThree;

    /**
     * 工单物料扩展字段4
     */
    @Schema(description = "工单物料扩展字段4")
    @TableField(value = "work_order_material_extend_field_four")
    private String workOrderMaterialExtendFieldFour;

    /**
     * 工单物料扩展字段5
     */
    @Schema(description = "工单物料扩展字段5")
    @TableField(value = "work_order_material_extend_field_five")
    private String workOrderMaterialExtendFieldFive;

    /**
     * 工单物料扩展字段6
     */
    @Schema(description = "工单物料扩展字段6")
    @TableField(value = "work_order_material_extend_field_six")
    private String workOrderMaterialExtendFieldSix;

    /**
     * 工单物料扩展字段7
     */
    @Schema(description = "工单物料扩展字段7")
    @TableField(value = "work_order_material_extend_field_seven")
    private String workOrderMaterialExtendFieldSeven;

    /**
     * 工单物料扩展字段8
     */
    @Schema(description = "工单物料扩展字段8")
    @TableField(value = "work_order_material_extend_field_eight")
    private String workOrderMaterialExtendFieldEight;

    /**
     * 工单物料扩展字段9
     */
    @Schema(description = "工单物料扩展字段9")
    @TableField(value = "work_order_material_extend_field_nine")
    private String workOrderMaterialExtendFieldNine;

    /**
     * 工单物料扩展字段10
     */
    @Schema(description = "工单物料扩展字段10")
    @TableField(value = "work_order_material_extend_field_ten")
    private String workOrderMaterialExtendFieldTen;

    /**
     * 投产检查结果（true--通过  false--不通过  null--空）
     */
    @Schema(description = "投产检查结果（true--通过  false--不通过  null--空）")
    @TableField(value = "invest_check_result")
    private Boolean investCheckResult;

    /**
     * 业务主体编码
     */
    @Schema(description = "业务主体编码")
    @TableField(value = "business_unit_code")
    private String businessUnitCode;

    /**
     * 业务主体名称
     */
    @Schema(description = "业务主体名称")
    @TableField(value = "business_unit_name")
    private String businessUnitName;

    /**
     * 外部审批编号
     */
    @Schema(description = "外部审批编号")
    @TableField("outer_approve_number")
    private String outerApproveNumber;

    /**
     * 原工单号
     */
    @Schema(description = "原工单号")
    @TableField(value = "original_work_order_number")
    private String originalWorkOrderNumber;

}
