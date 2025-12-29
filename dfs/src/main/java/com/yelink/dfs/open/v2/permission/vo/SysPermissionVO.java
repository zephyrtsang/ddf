package com.yelink.dfs.open.v2.permission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zhengfu
 * @Date: 2020/11/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class SysPermissionVO {

    /**
     * 权限id
     */
    @Schema(description = "权限id")
    private String id;
    /**
     * 权限代码
     */
    @Schema(description = "权限名称")
    private String name;
    /**
     * 权限对应的路径
     */
    @Schema(description = "权限路径")
    private String path;

    /**
     * 类型：0-目录（一级权限）   1-二级权限   2-按钮 3-三级权限 DEFAULT NULL
     */
    @Schema(description = "类型：0-目录（一级权限）   1-二级权限   2-按钮 3-三级权限 DEFAULT NULL")
    private Integer type;

    /**
     * 服务名称
     */
    @Schema(description = "服务名称")
    private String serviceName;

}
