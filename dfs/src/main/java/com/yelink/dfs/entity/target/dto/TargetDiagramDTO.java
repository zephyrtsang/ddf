package com.yelink.dfs.entity.target.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/5/27 14:57
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TargetDiagramDTO {
    /**
     * 指标中文名
     */
    private String targetName;
    /**
     * 平均值
     */
    private Double average;
    /**
     * 指标单位
     */
    private String unit;
    /**
     * 指标记录
     */
    private List<BatchAndTargetValDTO> batchAndTarget;
    /**
     * 本次灭菌时长
     */
    private Long theSterilizationTime;
    /**
     * 上次灭菌时长
     */
    private Long lastSterilizationTime;
    /**
     * 本次灭菌开始时间
     */
    private String theSterilizationStartTime;
    /**
     * 本次灭菌结束时间
     */
    private String theSterilizationEndTime;
    /**
     * 本次灭菌开始时间
     */
    private String lastSterilizationStartTime;
    /**
     * 本次灭菌结束时间
     */
    private String lastSterilizationEndTime;
    /**
     * 批次号
     */
    private String batch;
    /**
     * 参考值
     */
    private Double referenceValue;
    /**
     * 上限
     */
    private Double referenceUpper;
    /**
     * 下限
     */
    private Double referenceLower;
}
