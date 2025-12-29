package com.yelink.dfs.open.v1.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description: 更新用户状态
 * @Author: Chensn
 * @Date: 2022/1/26 17:16
 * @Version:1.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysUserUpdateStateDTO {


    @Schema(description = "用户id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "用户id不能为空")
    private String userId;

    /**
     * 禁用disable/启用enable状态
     */
    @Schema(description = "禁用disable/启用enable状态", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "状态不能为空")
    private String state;

    /**
     * 操作用户
     */
    @Schema(description = "操作用户")
    private String updateBy;


}
