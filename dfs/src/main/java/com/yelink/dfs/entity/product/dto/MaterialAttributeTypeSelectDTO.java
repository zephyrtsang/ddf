package com.yelink.dfs.entity.product.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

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
public class MaterialAttributeTypeSelectDTO extends CommSelectPageDTO {

    /**
     * 分类编码
     */
    @Schema(description = "分类编码")
    private String attributeTypeCode;

    /**
     * 分类名称
     */
    @Schema(description = "分类名称")
    private String attributeTypeName;

    /**
     * 父级分类名称
     */
    @Schema(description = "父级分类名称")
    private String parentName;

    /**
     * 分类编码，逗号分隔
     */
    @Schema(description = "分类编码")
    private String attributeTypeCodes;

}
