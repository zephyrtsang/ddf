package com.yelink.dfs.open.v1.role.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RoleDetailDTO {

    /**
     * 角色名
     */
    @Schema(description = "角色名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

}
