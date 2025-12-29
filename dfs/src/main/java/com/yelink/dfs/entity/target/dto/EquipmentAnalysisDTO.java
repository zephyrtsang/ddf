package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author xiong
 * 设备分析
 * @Date 2021/6/16 11:22
 */
@Data
@Builder
@AllArgsConstructor
public class EquipmentAnalysisDTO {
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
     * 参考值
     */
    private Double referenceValue;
    /**
     * 参考值上限
     */
    private Double reference_upper;
    /**
     * 参考值下限
     */
    private Double reference_lower;
    /**
     * 单个批次指标记录
     */
    private List<BatchAndTargetValDTO> batchAndTarget;
    /**
     * 多个批次按批次分组后的记录
     */
    private Map<String, List<IndicatorEntityDTO>> moreBatchAndTarget;

}
