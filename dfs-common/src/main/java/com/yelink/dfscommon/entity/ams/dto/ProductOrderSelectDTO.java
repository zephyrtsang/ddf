package com.yelink.dfscommon.entity.ams.dto;

import com.yelink.dfscommon.dto.CommMaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/24 16:43
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderSelectDTO extends CommSelectPageDTO {
    /**
     * 订单编号
     */
    @Schema(description = "订单编号")
    private String orderNumber;

    /**
     * 订单编号
     */
    @Schema(description = "订单编号")
    private List<String> orderNumbers;
    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;
    /**
     * 状态(可选多个状态，逗号分割)
     */
    @Schema(description = "状态(可选多个状态，逗号分割)")
    private String states;
    
    /**
     * 排程状态(可选多个状态，逗号分割)
     */
    @Schema(description = "状态(可选多个状态，逗号分割)")
    private String schedulingStatus;

    /**
     * 车间
     */
    @Schema(description = "车间")
    private String gridCodes;

    /**
     * 物料是否齐备
     */
    @Schema(description = "物料是否齐备")
    private Boolean materialIsComplete;

    /**
     * 关联的根生产订单
     */
    @Schema(description = "关联的根生产订单")
    private String relatedRootOrderNum;

    /**
     * 关联的上级生产订单号
     */
    @Schema(description = "关联的上级生产订单号")
    private String relatedOrderNum;
    /**
     * 完成率,单选
     */
    @Schema(description = "完成率,单选")
    private String progress;
    /**
     * 优先级(可选多个状态，逗号分割)
     */
    @Schema(description = "优先级(可选多个状态，逗号分割)")
    private String priorities;
    /**
     * 合单状态(可选多个状态，逗号分割)
     */
    @Schema(description = "合单状态(可选多个状态，逗号分割)")
    private String mergedStates;
    /**
     * 关联的合单号
     */
    @Schema(description = "关联的合单号")
    private String mergeOrderNumber;
    /**
     * 计划生产开始时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "计划生产开始时间 yyyy-MM-dd HH:mm:ss")
    private String plannedStartTime;
    /**
     * 计划生产开始时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "计划生产开始时间 yyyy-MM-dd HH:mm:ss")
    private String plannedEndTime;
    /**
     * 计划生产完成时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "计划生产完成时间 yyyy-MM-dd HH:mm:ss")
    private String plannedCompletionStartTime;
    /**
     * 计划生产完成时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "计划生产完成时间 yyyy-MM-dd HH:mm:ss")
    private String plannedCompletionEndTime;
    /**
     * 交货期 yyyy-MM-dd HH:mm:ss
     * 要货日期
     */
    @Schema(description = "交货期 yyyy-MM-dd HH:mm:ss 要货日期")
    private String planDeliveryStartTime;
    /**
     * 交货期 yyyy-MM-dd HH:mm:ss
     * 要货日期
     */
    @Schema(description = "交货期 yyyy-MM-dd HH:mm:ss 要货日期")
    private String planDeliveryEndTime;
    /**
     * 下单日期开始时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "下单日期开始时间 yyyy-MM-dd HH:mm:ss")
    private String orderStartTime;
    /**
     * 下单日期结束时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "下单日期结束时间 yyyy-MM-dd HH:mm:ss")
    private String orderEndTime;
    /**
     * 销售订单编号
     */
    @Schema(description = "销售订单编号")
    private String saleOrderCode;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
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
     * 审批状态:多选
     */
    @Schema(description = "审批状态:多选")
    private String  approvalStatuses;
    /**
     * 审批时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "审批时间 yyyy-MM-dd HH:mm:ss")
    private String approvalStartTime;
    /**
     * 审批时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "审批时间 yyyy-MM-dd HH:mm:ss")
    private String approvalEndTime;
    /**
     * 导入时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "导入时间 yyyy-MM-dd HH:mm:ss")
    private String importStartTime;
    /**
     * 导入时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "导入时间 yyyy-MM-dd HH:mm:ss")
    private String importEndTime;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    private String customerCode;
    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    private String customerName;
    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createName;
    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateName;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private CommMaterialEntitySelectDTO materialFields;

    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    protected List<MaterialSkuSelectDTO> materialSkus;

    /**
     * 实际开始时间起始 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "实际开始时间起始 yyyy-MM-dd HH:mm:ss")
    private String actualProductStartTimeBegin;
    /**
     * 实际开始时间截至 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "实际开始时间截至 yyyy-MM-dd HH:mm:ss")
    private String actualProductStartTimeEnd;
    
    
    /**
     * 实际完成时间起始 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "实际开始时间起始 yyyy-MM-dd HH:mm:ss")
    private String actualProductEndTimeBegin;
    /**
     * 实际完成时间截至 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "实际开始时间截至 yyyy-MM-dd HH:mm:ss")
    private String actualProductEndTimeEnd;

}
