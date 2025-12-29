package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 批量查询参数DTO
 * 
 * @author system
 * @date 2024-08-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchQueryParamDTO {
    
    /**
     * 工单号
     */
    private String workOrderNumber;
    
    /**
     * 记录日期
     */
    private Date recordDate;
    
    /**
     * 流水码列表
     */
    private List<String> productFlowCodes;
    
    /**
     * 批次号（用于结果映射）
     */
    private String batchCode;
}
