package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/6/15 16:39
 */
@Data
@Builder
@AllArgsConstructor
public class BatchAndTargetValDTO {
    /**
     * 批次号
     */
    private String batch;
    /**
     * 批次名称
     */
    private String batchName;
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
    private Double referenceUpper;
    /**
     * 参考值下限
     */
    private Double referenceLower;
    /**
     * 指标记录
     */
    private List<IndicatorEntityDTO> targetList;

}
