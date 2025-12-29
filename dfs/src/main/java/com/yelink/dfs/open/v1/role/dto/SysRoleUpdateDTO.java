package com.yelink.dfs.open.v1.role.dto;

import com.yelink.dfscommon.constant.dfs.EnabledEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description: 角色新增DTO
 * @Author: Chensn
 * @Date: 2022/11/29
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysRoleUpdateDTO {

    /**
     * 角色id
     */
    @Schema(description = "角色id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "角色id不能为空")
    private Integer id;

    /**
     * 系统操作人
     */
    @Schema(description = "系统操作人", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "系统操作人不能为空")
    private String operatingUser;

    /**
     * 角色名
     */
    @Schema(description = "角色名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "角色名不能为空")
    private String name;

    /**
     * 角色代号名
     */
    @Schema(description = "角色代号名")
    private String roleCode;

    /**
     * 角色等级  从小到大  1大于2
     */
    @Schema(description = "角色等级")
    private int roleLevel;

    /**
     * 启用状态 enum('enable','disable')  DEFAULT 'enable' COMMENT '启用''ENABLE''  关闭''DISABLE'''
     */
    @Schema(description = "启用状态 enum('enable','disable') DEFAULT 'enable' COMMENT '启用''ENABLE'' 关闭''DISABLE'''")
    private EnabledEnum status;

    /**
     * 角色说明
     */
    @Schema(description = "角色说明")
    private String description;

    /**
     * 是否全选工作中心 1-是 0-否
     */
    @Schema(description = "是否全选工作中心 1-是 0-否")
    private Boolean allWorkCenter;

}
