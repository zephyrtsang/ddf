package com.yelink.dfs.open.v2.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.open.v2.order.vo.WorkOrderExtendFieldVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderHoursVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderTeamMemberVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;


/**
 * @Description: 工单更新接口
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderUpdateDTO {

    @Schema(description = "工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workOrderNumber;

    @Schema(description = "工单名称")
    private String workOrderName;

    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startDate;

    @Schema(description = "截止时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;

    @Schema(description = "实际开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualStartDate;

    @Schema(description = "实际结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualEndDate;

    @Schema(description = "状态 1-创建、2-发放、3-投入、4-挂起、5-完成、6-关闭、7-取消")
    private Integer state;

    @Schema(description = "派工状态 toBeAssigned-待派工、assigned-已派工")
    private String assignmentState;

    @Schema(description = "计划数量")
    private Double planQuantity;

    @Schema(description = "关联销售订单的物料行id")
    private Integer relateOrderMaterialId;

    @Schema(description = "物料编号")
    private String materialCode;

    @Schema(description = "不合格量")
    private Double unqualified;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "理论工作时长")
    private Double theoreticalWorkingHours;

    @Schema(description = "业务类型")
    private String businessType;

    @Schema(description = "单据类型, 系统内置 1-正常工单 2-返回工单,dfs3.13版本支持自定义单据类型")
    private String orderType;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateDate;

    @Schema(description = "已完成数量")
    private Double finishCount;

    @Schema(description = "投入数量")
    private Double inputTotal;

    @Schema(description = "优先级")
    private String priority;

    @Schema(description = "生产订单号，用逗号隔开")
    private String productOrderNumber;

    @Schema(description = "销售订单号，用逗号隔开")
    private String saleOrderNumber;

    @Schema(description = "关联的销售订单物料行号")
    private Integer relatedSaleOrderMaterialLineNumber;

    @Schema(description = "报工系数")
    private Double coefficient;

    @Schema(description = "是否下发")
    private Boolean issue;

    @Schema(description = "工艺编号")
    private String craftCode;

    @Schema(description = "产前状态")
    private Boolean prenatalStatus;

    @Schema(description = "工单执行状态")
    private String executionStatus;
    @Schema(description = "时差")
    private Double timeDifference;

    @Schema(description = "调机时长")
    private String workOrderRecordTime;

    @Schema(description = "排产数量")
    private Double productCount;

    @Schema(description = "待排数量")
    private Double pendentQuantity;

    @Schema(description = "流转数量")
    private Double inStockCount;

    @Schema(description = "供应商编码")
    private String supplierCode;

    @Schema(description = "流转时长")
    private Double circulationDuration;

    @Schema(description = "排产状态(0-不可排,1-待排产,2-已排产)")
    private Integer planState;

    @Schema(description = "特征参数skuId")
    private Integer skuId;

    @Schema(description = "是否已打印")
    private Boolean isPrint;

    @Schema(description = "外部审批编号")
    private String outerApproveNumber;

    @Schema(description = "业务主体编码")
    private String businessUnitCode;

    @Schema(description = "工单关联的计划员")
    private WorkOrderMagUpdateDTO workOrderMagVO;

    @Schema(description = "工单绑定的客户对象")
    private WorkOrderCustomerUpdateDTO workOrderCustomerVO;

    @Schema(description = "工单绑定的客户物料对象")
    private WorkOrderCustomerMaterialUpdateDTO workOrderCustomerMaterialVO;

    @Schema(description = "工单关联的排程对象")
    private WorkOrderSchedulingUpdateDTO schedulingVO;

    @Schema(description = "关联的工作中心")
    private WorkOrderRelatedWorkCenterUpdateDTO workCenter;

    @Schema(description = "绑定的生产基本单元列表")
    private List<WorkOrderBasicUnitRelationUpdateDTO> productBasicUnits;

    @Schema(description = "关联资源信息")
    private List<WorkOrderRelevanceUpdateDTO> relatedResources;

    @Schema(description = "工单投产班组成员列表")
    private List<WorkOrderTeamMemberVO> workOrderTeamEntities;

    @Schema(description = "投产检查结果信息")
    private WorkOrderInvestCheckResultUpdateDTO workOrderInvestCheckResult;

    @Schema(description = "关联的库存相关数量信息")
    private WorkOrderWarehouseRelationUpdateDTO warehouse;

    @Schema(description = "审批字段")
    private OrderApprovalUpdateDTO orderApprovalVO;

    @Schema(description = "关联的工艺工序信息")
    private List<WorkOrderCraftProcedureRelationUpdateDTO> craftProcedure;

    @Schema(description = "关联的项目合同信息")
    private WorkOrderProjectRelationUpdateDTO projectContractInfo;

    @Schema(description = "工单相关工时信息")
    private WorkOrderHoursVO workOrderHours;

    @Schema(description = "工单扩展字段信息")
    private WorkOrderExtendFieldVO workOrderExtendFieldVO;

    @Schema(description = "批次相关信息")
    private WorkOrderBatchUpdateDTO batch;
}
