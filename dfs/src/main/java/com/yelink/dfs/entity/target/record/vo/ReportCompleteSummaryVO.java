package com.yelink.dfs.entity.target.record.vo;

import com.yelink.dfscommon.entity.dfs.SkuEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 完工汇总
 *
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReportCompleteSummaryVO {

    @Schema(description = "工单号")
    private String workOrderNumber;

    @Schema(description = "物料id")
    private Integer materialId;

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "skuId")
    private Integer skuId;

    @Schema(description = "sku信息")
    private SkuEntity sku;

    @Schema(description = "产出数量")
    private Double produceQuantity;

    @Schema(description = "不良数量")
    private Double unqualifiedQuantity;

    @Schema(description = "已下推数量")
    private Double pushDownedQuantity;

    @Schema(description = "已下推次数")
    private Integer pushDownedCount;

    @Schema(description = "批次信息")
    private List<BatchInfo> batchInfos;

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BatchInfo {

        @Schema(description = "批次号")
        private String barCode;

        @Schema(description = "数量")
        private Double quantity;

        @Schema(description = "完成数量")
        private Double finishQuantity;

        @Schema(description = "不良数量")
        private Double unqualifiedQuantity;

        @Schema(description = "入库数量")
        private Double inventoryQuantity;
    }
}
