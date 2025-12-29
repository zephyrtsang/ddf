package com.yelink.dfs.entity.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: 工位看板--工作效率、合格率、暂停时长、工作时长
 * @Author: zengzhengfu
 * @Date: 2021/3/10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacRateDTO {

    /**
     * 工位名称
     */
    private String fname;
    /**
     * 产线名称
     */
    private String lineName;
    /**
     * 车间名称
     */
    private String gname;
    /**
     * 厂区名称
     */
    private String aname;
    /**
     * 工位负责人姓名
     */
    private String magNickname;
    /**
     * 工位负责人电话
     */
    private String magPhone;
    /**
     * 工位状态
     */
    private String state;
    /**
     * 工单号
     */
    private String workOrder;
    /**
     * 工位订单号
     */
    private String order;
    /**
     * OEE
     */
    private Double oee;
    /**
     * 计划总数量
     */
    private Integer planCount;
    /**
     * 已完成数量
     */
    private Integer finishCount;
    /**
     * 不合格数量
     */
    private Integer unqualifiedCount;
    /**
     * 性能利用率
     */
    private Double performanceEfficiency;
    /**
     * 时间利用率
     */
    private Double timeEfficiency;
    /**
     * 工作效率
     */
    private Double efficiency;
    /**
     * 合格率
     */
    private Double qualificationRate;
    /**
     * 当天加工时长
     */
    private Long duration;
    /**
     * 当天停止时长
     */
    private Long stop;

}

