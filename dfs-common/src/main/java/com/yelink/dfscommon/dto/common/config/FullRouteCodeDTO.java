package com.yelink.dfscommon.dto.common.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 *
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FullRouteCodeDTO implements Serializable {

    /**
     * 配置的小程序/web页面路由
     */
    @Schema(description = "配置的小程序/web页面路由")
    private String fullRouteCode;

    /**
     * 配置的全路径编码
     */
    @Schema(description = "配置的全路径编码")
    private String fullPathCode;

    /**
     * 用户名，用于角色权限隔离
     */
    @Schema(description = "用户名，用于角色权限隔离")
    private String userName;

}
