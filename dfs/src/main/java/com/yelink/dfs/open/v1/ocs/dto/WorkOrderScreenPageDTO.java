package com.yelink.dfs.open.v1.ocs.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderScreenPageDTO {

    /**
     * 工单
     */
    private String productOrderNumber;

    /**
     * 工单
     */
    private String workOrderNumber;

    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 计划数量
     */
    private Double planQuantity;

    /**
     * 产出数量
     */
    private Double produceQuantity;

    /**
     * 不良数量
     */
    private Double unqualifiedQuantity;

    /**
     * 直通数量
     */
    private Double directAccessQuantity;

    /**
     * 记录日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 最新统计时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    /**
     * 达成率
     */
    private Double completeRate;

    /**
     * 直通率
     */
    private Double throughRate;

    /**
     * 产能
     */
    private Double capacity;

    /**
     * 理论人员数
     */
    private Integer theoryStaffNum;

    /**
     * 状态
     */
    private Integer state;

    /**
     * 工单状态名称
     */
    private String stateName;

    /**
     * 当日在岗人数
     */
    private Double workingPeopleQuantity;

    /**
     * 实际投入工时
     */
    private Double actualWorkingHour;

    /**
     * 理论产出工时 = 工单产出数 / 标准产能 * 理论生产人数
     */
    private Double theoryWorkingHour;
    /**
     * 生产效率 = 实际产出工时 / 理论投入工时 * 100%
     */
    private Double productEfficiencyRate;
    /**
     * 绩效 = 生产效率 - 1
     */
    private Double achievements;

    /**
     * 产线名称
     */
    private String lineName;

    /**
     * 计划完成日期（对应生产订单）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planProductEndTime;

    /**
     * 实际开始日期（对应生产订单）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualProductStartTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 订单达成率:生产数量/计划生产数量
     */
    private Double orderFulfillmentRate;




}
