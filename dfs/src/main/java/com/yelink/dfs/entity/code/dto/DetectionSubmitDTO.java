package com.yelink.dfs.entity.code.dto;

import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * RF检测工位机、电声检测工位机
 * 确认并提交-实体数据
 *
 * @author sunwu
 * @Date 2022/12/7 17:24
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DetectionSubmitDTO {
    /**
     * 工位id
     */
    Integer fid;
    /**
     * 生产流水码
     */
    String productFlowCode;
    /**
     * 工艺工序id
     */
    private Integer craftProcedureId;
    /**
     * 指标数据
     */
    private List<IndicatorEntityDTO> targetLatestValues;

}
