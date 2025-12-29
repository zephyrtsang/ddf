package com.yelink.dfscommon.dto;

import com.yelink.dfscommon.entity.MaterialEntityDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用于工单查询条件的对象
 *
 * @author xiong
 * @Date 2021/12/10 11:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkOrderSelectCommonDTO {
    /**
     * 工单编号
     */
    private String workOrderNumber;
    /**
     * 工单名称
     */
    private String workOrderName;
    /**
     * 是否为父工单
     */
    private Boolean isParent;

    /**
     * 状态 多个逗号隔开
     */
    private String state;

    /**
     * 审批状态
     */
    private Integer approvalStatus;
    /**
     * 审批人
     */
    private String approver;
    /**
     * 创建开始时间
     */
    private String startTime;
    /**
     * 创建结束时间
     */
    private String endTime;
    /**
     * 计划开始时间
     */
    private String planStartTime;
    /**
     * 计划结束时间
     */
    private String planEndTime;
    /**
     * 实际开始时间
     */
    private String actualStartTime;
    /**
     * 实际结束时间
     */
    private String actualEndTime;
    /**
     * 计划完成开始时间
     */
    private String planCompleteStartTime;
    /**
     * 计划完成结束时间
     */
    private String planCompleteEndTime;
    /**
     * 实际完成开始时间
     */
    private String actualCompleteStartTime;
    /**
     * 实际完成结束时间
     */
    private String actualCompleteEndTime;
    /**
     * 产线id
     */
    private String lineId;
    /**
     * 物料编号
     */
    private String materialCode;
    /**
     * 物料名称
     */
    private String materialName;
    /**
     * 分页参数
     */
    private Integer current;
    /**
     * 分页参数
     */
    private Integer size;

    /**
     * 销售订单编号
     */
    private String saleOrderNumber;
    /**
     * 执行状态
     */
    private String executionStatus;

    /**
     * 更新开始时间
     */
    private String updateStartTime;
    /**
     * 更新结束时间
     */
    private String updateEndTime;
    /**
     * 物料类型
     */
    private Integer materialType;
    /**
     * 备注
     */
    private String remark;

    /**
     * 物料规格
     */
    private String materialStandard;
    /**
     * 物料 图号
     */
    private String drawingNumber;

    /**
     * 进度（完成率）
     */
    private String completionRate;

    /**
     * 生产订单编号
     */
    private String productOrderNumber;

    /**
     * 物料字段
     */
    private MaterialEntityDTO materialField;
}
