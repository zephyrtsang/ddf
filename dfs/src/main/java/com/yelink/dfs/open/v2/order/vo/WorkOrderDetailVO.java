package com.yelink.dfs.open.v2.order.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.open.v2.common.dto.AppendixDTO;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatContainer;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.dfscommon.dto.dfs.PushDownIdentifierInfoDTO;
import com.yelink.dfscommon.vo.dfs.WorkOrderRelevanceVO;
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
public class WorkOrderDetailVO {

    @Schema(description = "工单id,工单物料行id")
    private Integer workOrderId;

    @Schema(description = "工单号")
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

    @Schema(description = "工单状态名称 0-创建 1-发放 2-完成 3-关闭 4-取消")
    private String stateName;

    @Schema(description = "派工状态 toBeAssigned-待派工、assigned-已派工")
    private String assignmentState;

    @Schema(description = "派工状态名称")
    private String assignmentStateName;

    @Schema(description = "计划数量")
    @UnitFormatColumn
    private Double planQuantity;

    @Schema(description = "关联销售订单的物料行id")
    private Integer relateOrderMaterialId;

    @UnitColumn
    @Schema(description = "物料编号")
    private String materialCode;

    @UnitFormatColumn
    @Schema(description = "不合格量")
    private Double unqualified;

    @Schema(description = "合格率(算法：完成数/（不良数+完成数）)")
    private Double passRate;

    @Schema(description = "进度（完成率）")
    private Double progress;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "备注名称")
    private String remarkName;

    @Schema(description = "理论工作时长")
    private Double theoreticalWorkingHours;

    @Schema(description = "业务类型")
    private String businessType;

    @Schema(description = "业务类型名称")
    private String businessTypeName;

    @Schema(description = "单据类型")
    private String orderType;

    @Schema(description = "单据类型名称")
    private String orderTypeName;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建人名称")
    private String createName;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "更新人名称")
    private String updateByName;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateDate;

    @UnitFormatColumn
    @Schema(description = "已完成数量")
    private Double finishCount;

    @UnitFormatColumn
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

    @Schema(description = "关联的生产订单物料行号")
    private Integer relatedProductOrderMaterialLineNumber;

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
    @Schema(description = "工单执行状态名称")
    private String executionStatusName;
    @Schema(description = "时差")
    private Double timeDifference;

    @Schema(description = "调机时长")
    private String workOrderRecordTime;

    @UnitFormatColumn
    @Schema(description = "排产数量")
    private Double productCount;

    @UnitFormatColumn
    @Schema(description = "待排数量")
    private Double pendentQuantity;

    @UnitFormatColumn
    @Schema(description = "流转数量")
    private Double inStockCount;

    @Schema(description = "供应商编码")
    private String supplierCode;

    @Schema(description = "工作中心id")
    private Integer workCenterId;

    @Schema(description = "工作中心的主资源类型, line为制造单元,device为设备,team为班组")
    private String workCenterType;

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
    @Schema(description = "业务主体名称")
    private String businessUnitName;

    @Schema(description = "关联工艺详情")
    private String haveCraft;

    @Schema(description = "关联的物料信息")
    private MaterialFieldVO materialFields;

    @Schema(description = "工单绑定的客户对象")
    private WorkOrderCustomerVO workOrderCustomerVO;

    @Schema(description = "工单关联的计划员")
    private WorkOrderMagVO workOrderMagVO;

    @Schema(description = "工单绑定的客户物料对象")
    private WorkOrderCustomerMaterialVO workOrderCustomerMaterialVO;

    @Schema(description = "工单关联的排程对象")
    private WorkOrderSchedulingVO schedulingVO;

    @Schema(description = "生产基本单元投产记录信息")
    private List<ProductBasicUnitInvestRecordVO> productBasicUnitInvestRecord;

    @Schema(description = "关联的工作中心")
    private WorkOrderRelatedWorkCenterVO workCenter;

    @Schema(description = "绑定的生产基本单元列表")
    private List<WorkOrderBasicUnitRelationVO> productBasicUnits;

    @Schema(description = "关联资源信息")
    private List<WorkOrderRelevanceVO> relatedResources;

    @Schema(description = "工单投产班组成员列表")
    private List<WorkOrderTeamMemberVO> workOrderTeamEntities;

    @Schema(description = "投产检查结果信息")
    private WorkOrderInvestCheckResultVO workOrderInvestCheckResult;

    @Schema(description = "关联的附件信息")
    private List<AppendixDTO> file;

    @Schema(description = "关联的库存相关数量信息")
    private WorkOrderWarehouseRelationVO warehouse;

    @Schema(description = "审批字段")
    private OrderApprovalVO orderApprovalVO;

    @Schema(description = "关联的工艺工序信息")
    private List<WorkOrderCraftProcedureRelationVO> craftProcedure;

    @Schema(description = "关联的包装方案信息")
    private List<WorkOrderPackageSchemeRelationVO> packageScheme;

    @Schema(description = "关联的项目合同信息")
    private WorkOrderProjectRelationVO projectContractInfo;

    @Schema(description = "工单计划信息")
    @UnitFormatContainer
    private List<WorkOrderPlanVO> workOrderPlan;

    @Schema(description = "工单相关工时信息")
    private WorkOrderHoursVO workOrderHours;

    @Schema(description = "工单扩展字段信息")
    private WorkOrderExtendFieldVO workOrderExtendFieldVO;

    @Schema(description = "关联的维修信息")
    private WorkOrderMainVO maintain;

    @Schema(description = "批次相关信息")
    private WorkOrderBatchVO batch;

    @Schema(description = "直通信息")
    private WorkOrderDirectAccessVO directAccess;

    @Schema(description = "下推标识信息列表")
    private List<PushDownIdentifierInfoDTO> pushDownIdentifierInfos;

    @Schema(description = "报工次数")
    private Long reportLineCount;

    @Schema(description = "批次")
    private Long reportLineBarCodeCount;

    @Schema(description = "数采完成数")
    private Double autoCount;

}
