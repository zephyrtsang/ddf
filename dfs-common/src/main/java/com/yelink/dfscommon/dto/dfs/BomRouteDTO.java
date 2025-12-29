package com.yelink.dfscommon.dto.dfs;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @description BOM树对象
 * @Date 2021/6/8
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomRouteDTO {
    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * BOM编码
     */
    @Schema(description = "BOM编码")
    private Integer skuId;
    /**
     * 子物料
     */
    @Schema(description = "子物料")
    private List<BomRouteDTO> childrenTree;
}
