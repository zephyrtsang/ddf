package com.yelink.dfs.open.v1.receipt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 单据查询
 * @author: wuzhipan
 * @time: 2023/11/09
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReceiptProjectContractDTO {


    /**
     * 项目ID
     */
    @Schema(description = "项目ID")
    private Integer projectDefineId;
}
