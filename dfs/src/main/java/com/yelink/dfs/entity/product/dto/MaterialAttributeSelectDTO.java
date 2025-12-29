package com.yelink.dfs.entity.product.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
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
public class MaterialAttributeSelectDTO extends CommSelectPageDTO {

    /**
     * 物料属性编码
     */
    @Schema(description = "物料属性编码")
    private String attributeCode;

    /**
     * 物料属性名称
     */
    @Schema(description = "物料属性名称")
    private String attributeName;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）多个逗号分割
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）多个逗号分割")
    private String states;

    /**
     * 单位
     */
    @Schema(description = "单位")
    private String unit;

    /**
     * 父级分类名称
     */
    @Schema(description = "父级分类名称")
    private String parentName;

    /**
     * 分类编码，逗号分隔
     */
    @Schema(description = "分类编码，逗号分隔")
    private String attributeTypeCodes;

    /**
     * 物料属性编码列表
     */
    @Schema(description = "物料属性编码")
    private List<String> attributeCodeList;

}
