package com.yelink.dfs.open.v1.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/12/31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentDeleteDTO {

    /**
     * 部门编码
     */
    @Schema(description = "部门编码")
    private String departmentCode;

    /**
     * 部门名称
     */
    @Schema(description = "部门名称")
    private String departmentName;

    /**
     * 是否删除子部门
     */
    @Schema(description = "是否删除子部门")
    private Boolean deleteChildren;
}
