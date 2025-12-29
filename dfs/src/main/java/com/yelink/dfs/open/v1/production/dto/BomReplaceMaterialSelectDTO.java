package com.yelink.dfs.open.v1.production.dto;

import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-04-06 19:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomReplaceMaterialSelectDTO extends BaseSortPageDTO {

    /**
     * bom编码
     */
    @Schema(description = "bom编码")
    private String bomCode;

    /**
     * 方案编号
     */
    @Schema(description = "方案编号")
    private String schemeCode;

    /**
     * 方案名称
     */
    @Schema(description = "方案名称")
    private String schemeName;

    /**
     * 主物料编码
     */
    @Schema(description = "主物料编码")
    private String mainMaterialCode;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 替代物料查询字段
     */
    @Schema(description = "替代物料查询字段")
    private MaterialEntitySelectDTO replaceMaterialFields;

}
