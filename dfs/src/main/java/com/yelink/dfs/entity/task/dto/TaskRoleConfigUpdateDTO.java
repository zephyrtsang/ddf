package com.yelink.dfs.entity.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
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
public class TaskRoleConfigUpdateDTO {


    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    @NotNull
    private String orderCategory;

    /**
     * 角色ids
     */
    @Schema(description = "角色ids")
    @NotNull
    private List<Integer> roleIds;


}
