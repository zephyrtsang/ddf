package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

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
public class MaterialSkuInsertResDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * skuId
     */
    @Schema(description = "skuId")
    private Integer skuId;

    /**
     * skuCode
     */
    @Schema(description = "skuCode")
    private String skuCode;

    /**
     * skuName
     */
    @Schema(description = "skuName")
    private String skuName;

}
