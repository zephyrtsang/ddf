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
 * 完工下推记录查询
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReportCompletePushDownRecordVO {
    /**
     * 源单据类型
     */
    @Schema(description = "源单据类型")
    private String sourceOrderType;

    /**
     * 源单据编码
     */
    @Schema(description = "源单据编码")
    private String sourceOrderNumber;

    private String sourceOrderBatch;

    private Integer sourceSkuId;

    private SkuEntity sourceSku;

    private String materialCode;

    private MaterialEntity material;

    /**
     * 目标单据类型
     */
    @Schema(description = "目标单据类型")
    private String targetOrderType;

    /**
     * 目标单据类型名称
     */
    @Schema(description = "目标单据类型名称")
    private String targetOrderTypeName;

    /**
     * 目标单据编号
     */
    @Schema(description = "目标单据编号")
    private String targetOrderNumber;

    /**
     * 源单据下推数量
     */
    @Schema(description = "源单据下推数量")
    private Double pushDownQuantity;

    @Schema(description = "创建人昵称")
    private String createByName;


}
