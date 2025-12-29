package com.yelink.dfs.open.v2.common.config.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 业务配置表
 *
 * @author zhenghengqiu
 * @Date 2023-04-17 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AppOnlineInsertDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 权限ID
     */
    @Schema(description = "权限ID")
    private String permissionId;

    /**
     * 权限路径
     */
    @Schema(description = "权限路径")
    private String permissionPath;

    /**
     * 小程序ID
     */
    @Schema(description = "小程序applicationId")
    private String applicationId;

    /**
     * 小程序名称
     */
    @Schema(description = "小程序名称")
    private String name;
}
