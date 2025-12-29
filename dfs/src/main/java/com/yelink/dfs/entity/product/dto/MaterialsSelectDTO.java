package com.yelink.dfs.entity.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Data
public class MaterialsSelectDTO extends MaterialEntitySelectDTO {

    /**
     * 是否查询bom信息
     * @param
     * @return
     */
    @Schema(description = "是否查询bom信息")
    private Boolean isShowBomInfo;

    /**
     * 是否查询库存信息
     * @param
     * @return
     */
    @Schema(description = "是否查询库存信息")
    private Boolean isShowStockInfo;

    /**
     * 是否仅查询简单的信息（不包含关联的数据）
     *
     * @param
     * @return
     */
    @Schema(description = "是否仅查询简单的信息（不包含关联的数据）")
    private Boolean isShowSimpleInfo;

}
