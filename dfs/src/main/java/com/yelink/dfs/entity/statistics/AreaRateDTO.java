package com.yelink.dfs.entity.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/3/24 14:34
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AreaRateDTO {

    /**
     * 名称
     */
    private String name;

    /**
     * 类型
     */
    private String type;

    /**
     * 状态
     */
    private String state;
    /**
     * 当天产量
     */
    private Integer count;
    /**
     * 当天不合格量
     */
    private Integer unqualified;
    /**
     * OEE
     */
    private Double oee;
    /**
     * 性能利用率
     */
    private Double performance;
    /**
     * 时间利用率
     */
    private Double timeEfficiency;
    /**
     * 合格率
     */
    private Double qualificationRate;

    /**
     * 产线编号
     */
    private String lineCodes;

    /**
     * 工单列表
     */
    private List<WorkOrderStateDTO> orders;
}
