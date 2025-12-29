package com.yelink.dfs.open.v2.material.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author AI Assistant
 * @description 物料类型详情查询DTO
 * @Date 2025-07-24
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class MaterialTypeDetailQueryDTO {

    /**
     * 物料类型编码(优先级比物料类型id高)
     */
    @Schema(description = "物料类型编码(优先级比物料类型id高)")
    private String materialTypeCode;

    /**
     * 物料类型id
     */
    @Schema(description = "物料类型id")
    private Integer materialTypeId;

}
