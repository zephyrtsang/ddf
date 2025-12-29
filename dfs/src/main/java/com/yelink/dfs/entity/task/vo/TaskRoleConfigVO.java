package com.yelink.dfs.entity.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * 任务配置: 新增
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskRoleConfigVO {

    private List<RoleVO> roles;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    private String orderCategory;
    @Schema(description = "单据类型名称")
    private String orderCategoryName;


    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RoleVO {
        private Integer id;
        private String name;
    }
}
