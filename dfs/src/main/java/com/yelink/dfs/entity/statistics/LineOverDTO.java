package com.yelink.dfs.entity.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @Description: 产线看板--时间利用率、性能利用率、良品率、OEE
 * @Author: zengzhengfu
 * @Date: 2021/3/10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LineOverDTO {

    /**
     * 产线名称
     */
    private String productionLineName;
    /**
     * 产线状态
     */
    private String state;
    /**
     * 产线状态码值   1--生产中，2-暂停，3-停止
     */
    private Integer stateCode;
    /**
     * 当前工单号
     */
    private String workOrder;
    /**
     * 关联订单号
     */
    private String order;
    /**
     * 计划总数量
     */
    private Integer planCount;
    /**
     * 已完成数量
     */
    private Double finishCount;
    /**
     * 不合格数量
     */
    private Integer unqualifiedCount;
    /**
     * 工单及时交付率
     */
    private Double finishRate;
    /**
     * 平均加工时长
     */
    private Long averageProductProcessTimes;
    /**
     * 不良率
     */
    private Double unqualifiedRate;
    /**
     * 进度
     */
    private Double progress;
    /**
     * 产品+版本
     */
    private String productVersion;

    private List<LineOverDTO> subLineOver;

}

