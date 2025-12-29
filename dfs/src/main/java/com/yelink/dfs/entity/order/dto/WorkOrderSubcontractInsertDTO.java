package com.yelink.dfs.entity.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工单委外 - 添加
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderSubcontractInsertDTO {

    @NotEmpty
    private String workOrderNumber;

    @NotEmpty
    private String supplierCode;

    @Min(0)
    private Double quantity;

}
