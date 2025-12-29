package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialSkuDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private List<String> materialCodes;

    /**
     * skuId
     */
    @Schema(description = "skuId")
    private List<Integer> skuIds;

    /**
     * 是否使用物料或sku查询
     */
    @Schema(description = "是否使用物料或sku查询")
    private Boolean useConditions = false;

}
