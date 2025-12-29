package com.yelink.dfs.entity.target.record.vo;

import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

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
public class ReportCompleteSummary2VO {

    @Schema(description = "工单号")
    private String workOrderNumber;

    @Schema(description = "工作中心名称")
    private String workCenterName;

    @Schema(description = "生产基本单元名称")
    private String productionBasicUnitName;

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "物料名称")
    private MaterialEntity material;

    @Schema(description = "skuId")
    private Integer skuId;

    @Schema(description = "sku信息")
    private SkuEntity sku;

    @Schema(description = "批次号")
    private String batch;

    @Schema(description = "产出数量")
    private Double produceQuantity;

    @Schema(description = "不良数量")
    private Double unqualifiedQuantity;

    @Schema(description = "已下推数量")
    private Double pushDownedQuantity;

    @Schema(description = "已下推次数")
    private Integer pushDownedCount;

}
