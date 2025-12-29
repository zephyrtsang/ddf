package com.yelink.dfs.open.v2.common.config.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 列配置保存对象
 * @author:
 * @time:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class ColumnConfDTO {

    @Schema(description = "模块类型编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String modularType;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "用户列信息json数据", requiredMode = Schema.RequiredMode.REQUIRED)
    private String columnInformation;
}
