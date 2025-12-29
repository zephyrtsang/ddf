package com.yelink.dfs.open.v2.material.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class MaterialDetailQueryDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码(优先级比物料id高)")
    private String materialCode;

    /**
     * 物料id
     */
    @Schema(description = "物料id")
    private Integer materialId;

}
