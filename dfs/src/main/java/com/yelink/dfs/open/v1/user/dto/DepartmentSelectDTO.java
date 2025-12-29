package com.yelink.dfs.open.v1.user.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description: 部门条件查询
 * @Author: zengzhengfu
 * @Date: 2023/8/14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentSelectDTO extends CommSelectPageDTO {

    /**
     * 部门名称
     */
    @Schema(description = "部门名称")
    private String departmentName;

    /**
     * 负责人
     */
    @Schema(description = "负责人")
    private String responsibleName;

    /**
     * 部门编码列表
     */
    @Schema(description = "部门编码列表")
    private List<String> departmentCodes;

}
