package com.yelink.dfs.open.v1.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 批量添加物料基础字段DTO
 *
 * @author system
 * @Date 2025-10-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BatchAddMaterialFieldDTO {

    @Schema(description = "所属小程序/菜单路由", requiredMode = Schema.RequiredMode.REQUIRED)
    private String route;

}

