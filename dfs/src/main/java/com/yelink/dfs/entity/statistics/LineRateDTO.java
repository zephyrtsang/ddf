package com.yelink.dfs.entity.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: 产线看板--时间利用率、性能利用率、良品率、OEE
 * @Author: zengzhengfu
 * @Date: 2021/3/10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LineRateDTO {

    /**
     * 车间名称
     */
    private String gname;
    /**
     * 车间负责人姓名
     */
    private String gmagNickname;
    /**
     * 车间负责人电话
     */
    private String gmagPhone;
    /**
     * 产线名称
     */
    private String productionLineName;
    /**
     * 产线负责人姓名
     */
    private String magNickname;
    /**
     * 产线负责人电话
     */
    private String magPhone;
    /**
     * 产线状态
     */
    private String state;
    /**
     * OEE
     */
    private Double oee;
    /**
     * 性能利用率
     */
    private Double performanceEfficiency;
    /**
     * 时间利用率
     */
    private Double timeEfficiency;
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

