package com.yelink.dfs.open.v1.pack.dto;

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
 * @Date: 2022/9/24
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PackageCodeParamDTO {

    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码", requiredMode = Schema.RequiredMode.REQUIRED)
    protected String packageSchemeCode;

}
