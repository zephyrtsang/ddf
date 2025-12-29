package com.yelink.dfs.open.v1.sys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 前端路由表路径对象
 * @author:
 * @time:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Schema(description = "前端路由表路径对象")
public class SysRouteSelectDTO {

    /**
     * 路由
     */
    @Schema(description = "路由", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "路由不能为空")
    private String path;

}
