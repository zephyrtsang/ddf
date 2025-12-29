package com.yelink.dfs.entity.statistics;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


/**
 * @Description: 产线看板--产线工位状态统计
 * @Author: zengzhengfu
 * @Date: 2021/3/10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkOrderOverall {

    /**
     * 工单号
     */
    private String workOrder;
    /**
     * 订单号
     */
    private String order;
    /**
     * 客户名
     */
    private String customer;
    /**
     * 计划总数量
     */
    private String planCount;
    /**
     * 计划总数量单位
     */
    private String planCountUnit;
    /**
     * 已完成数量
     */
    private String finishCount;
    /**
     * 已完成数量单位
     */
    private String finishCountUnit;
    /**
     * 不良品数量
     */
    private String unqualifiedCount;
    /**
     * 不良品数量单位
     */
    private String unqualifiedCountUnit;
    /**
     * 计划交付时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date planDate;
    /**
     * 实际交付时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date handOverDate;
    /**
     * 成品平均加工时长
     */
    private long averageProcessDuration;

}

