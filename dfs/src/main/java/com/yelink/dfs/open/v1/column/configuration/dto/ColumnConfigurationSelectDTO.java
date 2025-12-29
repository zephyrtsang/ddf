package com.yelink.dfs.open.v1.column.configuration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/11/25
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class ColumnConfigurationSelectDTO {

    /**
     * 用户名
     */
    @Schema(description = "用户名，默认当前登录用户")
    private String username;

    /**
     * 类型
     */
    @Schema(description = "类型")
    private String modularType;


}
