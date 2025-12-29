package com.yelink.dfs.entity.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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
public class TaskConfigUpdateDTO {


    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    @NotNull
    private String orderCategory;

    /**
     * 任务组类型
     */
    @Schema(description = "任务组类型")
    @NotNull
    private String taskGroupType;


    /**
     * 目标数量
     */
    @Schema(description = "目标数量字段")
    @NotBlank
    private String targetQuantityColumn;

    /**
     * 进展数量
     */
    @Schema(description = "进展数量字段")
    @NotBlank
    private String progressQuantityColumn;


    @Schema(description = "任务组人")
    @NotEmpty
    @Valid
    private List<TaskConfigGroupDTO> groups;
}
