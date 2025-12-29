package com.yelink.dfs.entity.target.metrics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetricsWorkOrderHourlyDeltaDTO {

    private String workOrderNumber;

    private Date recordTime;

    private Double deltaProduceQuantity;
    private Double deltaUnqualifiedQuantity;


}
