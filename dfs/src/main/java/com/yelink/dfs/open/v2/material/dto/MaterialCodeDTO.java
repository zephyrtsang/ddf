package com.yelink.dfs.open.v2.material.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhenghengqiu
 * @Date 2025/3/24 16:26
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialCodeDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "物料编码不能为空")
    private String materialCode;
}
