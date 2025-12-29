package com.yelink.dfs.open.v1.material.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/6/18
 */
@EqualsAndHashCode(callSuper = false)
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(subTypes = MaterialDTO.class)
public class UpdateInsertMaterialDTO extends MaterialDTO {

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）")
    protected Integer state;

    /**
     * 物料类型id
     */
    @Schema(description = "物料类型id，物料类型id必填或物料类型名称必填")
    private Integer type;

    /**
     * 物料类型名称
     */
    @Schema(description = "物料类型名称，物料类型id必填或物料类型名称必填")
    private String typeName;

    /**
     * 是否自动创建物料类型
     */
    @Schema(description = "是否自动创建物料类型，默认否")
    private Boolean isCreateMaterialType;

    /**
     * 是否自动创单位
     */
    @Schema(description = "是否自动创单位，默认否")
    private Boolean isCreateUnit;

    public Boolean getIsCreateMaterialType() {
        return isCreateMaterialType != null && isCreateMaterialType;
    }

    public Boolean getIsCreateUnit() {
        return isCreateUnit != null && isCreateUnit;
    }

}
