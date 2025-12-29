package com.yelink.dfscommon.dto.pushdown.item;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PushDownRecordSelectDTO extends BasePageDTO {

    /**
     * 源单据类型
     */
    @Schema(description = "源单据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String sourceOrderType;

    /**
     * 源单据编号
     */
    @Schema(description = "源单据编号")
    private String sourceOrderNumber;

    /**
     * 源单据物料编码
     */
    @Schema(description = "源单据物料编码")
    private String materialCode;

    /**
     * 源单据编号
     */
    @Schema(description = "源单据编号")
    private List<String> sourceOrderNumbers;

    /**
     * 源单据物料行id
     */
    @Schema(description = "源单据物料行id")
    private Integer sourceOrderMaterialId;

    /**
     * 源单据物料行id
     */
    @Schema(description = "源单据物料行id")
    private List<Integer> sourceOrderMaterialIds;

    /**
     * 源单据skuId
     */
    @Schema(description = "源单据skuId")
    private Integer sourceSkuId;

    /**
     * 源单据批次号
     */
    @Schema(description = "源单据批次号")
    private String sourceOrderBatch;

    /**
     * 目标单据类型
     */
    @Schema(description = "目标单据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String targetOrderType;

    /**
     * 目标单据编号
     */
    @Schema(description = "目标单据编号(模糊查询)")
    private String targetOrderNumber;

    /**
     * 目标单据编号
     */
    @Schema(description = "目标单据编号")
    private List<String> targetOrderNumbers;

    /**
     * 目标单据物料编码
     */
    @Schema(description = "目标单据物料编码")
    private List<String> targetOrderMaterialCodes;

    /**
     * 目标单据物料行id
     */
    @Schema(description = "目标单据物料行id")
    private List<Integer> targetOrderMaterialIds;

    /**
     * 本次下推的标识
     */
    @Schema(description = "本次下推的标识")
    private String pushDownCode;

}
