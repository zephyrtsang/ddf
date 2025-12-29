package com.yelink.dfs.entity.target.record.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 完工下推记录查询
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReportCompletePushDownSelectDTO {

    @NotBlank
    private String workOrderNumber;

    private Integer skuId;
    /**
     * 允许空批次
     */
    private String barCode;


}
