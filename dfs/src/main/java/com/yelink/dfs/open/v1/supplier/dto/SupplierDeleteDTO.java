package com.yelink.dfs.open.v1.supplier.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/12/31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierDeleteDTO {

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    private String code;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    private String name;


}
