package com.yelink.dfs.open.v1.material.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;
import java.util.Set;

/**
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SkuDetailDTO {

    /**
     * sku集合
     */
    @Schema(description = "skuIds")
    protected Set<Integer> skuIds;

    /**
     * skuId
     */
    @Schema(description = "skuId")
    protected Integer skuId;

    /**
     * sku编码
     */
    @Schema(description = "sku编码")
    protected String code;

    /**
     * sku名称
     */
    @Schema(description = "sku名称")
    protected String name;

    /**
     * sku名称
     */
    @Schema(description = "sku名称")
    protected List<String> names;

}
