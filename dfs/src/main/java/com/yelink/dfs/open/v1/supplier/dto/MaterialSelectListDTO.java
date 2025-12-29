package com.yelink.dfs.open.v1.supplier.dto;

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
 * @Date: 2022/9/23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialSelectListDTO {

    /**
     * 供应商id
     */
    @Schema(description = "供应商id")
    private Integer supplierId;

    /**
     * 物料id
     */
    @Schema(description = "物料id")
    private Integer materialId;

    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;

    /**
     * 当前页条数
     */
    @Schema(description = "当前页条数")
    private Integer size;


}
