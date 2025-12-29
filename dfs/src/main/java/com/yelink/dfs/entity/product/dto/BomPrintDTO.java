package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/4 19:31
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class BomPrintDTO extends CommSelectPageDTO {

    /**
     * 标签规则id
     */
    @Schema(description = "标签规则id")
    private Integer ruleId;

    @Schema(description = "bom物料清单列表")
    private List<BomRawMaterialEntity> materialList;
}
