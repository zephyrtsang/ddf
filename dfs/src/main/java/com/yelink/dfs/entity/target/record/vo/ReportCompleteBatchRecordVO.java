package com.yelink.dfs.entity.target.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 完工批次记录
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReportCompleteBatchRecordVO {

    @Schema(description = "批次号")
    private String batch;

    @Schema(description = "物料")
    private String materialCode;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "sku名称(空批次可能存在多个)")
    private String skuNames;

    @Schema(description = "计划数")
    private Double count;

    @Schema(description = "报工完成数")
    private Double finishQuantity;

    @Schema(description = "入库数")
    private Double inventoryQuantity;





}
