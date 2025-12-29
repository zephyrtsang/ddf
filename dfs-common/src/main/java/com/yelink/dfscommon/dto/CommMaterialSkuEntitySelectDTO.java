package com.yelink.dfscommon.dto;

import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 用来代替 MaterialEntity和特征参数sku 的查询条件
 *
 * @author sunwu
 * @Date 2022/8/16 9:47
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CommMaterialSkuEntitySelectDTO {

    /**
     * 物料基本字段
     */
    @Schema(description = "物料基本字段")
    private CommMaterialEntitySelectDTO materialFields;

    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    protected List<MaterialSkuSelectDTO> materialSkus;

}
