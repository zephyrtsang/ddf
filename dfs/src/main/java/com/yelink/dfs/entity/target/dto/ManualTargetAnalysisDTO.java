package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/7/9 15:54
 * 手懂采集指标设备分析DTO
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ManualTargetAnalysisDTO {
    /**
     * 指标记录
     */
    private List<IndicatorEntityDTO> targetRecord;

}
