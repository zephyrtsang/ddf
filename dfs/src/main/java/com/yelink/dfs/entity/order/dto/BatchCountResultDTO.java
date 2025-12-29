package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 批量查询结果DTO
 * 
 * @author system
 * @date 2024-08-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchCountResultDTO {
    
    /**
     * 工单号
     */
    private String workOrderNumber;
    
    /**
     * 批次号
     */
    private String batchCode;
    
    /**
     * 统计数量
     */
    private Double count;
}
