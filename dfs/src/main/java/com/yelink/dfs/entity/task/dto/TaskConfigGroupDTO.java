package com.yelink.dfs.entity.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * 任务配置组: 新增
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskConfigGroupDTO {


    /**
     * 任务组
     */
    @Schema(description = "任务组")
    @NotBlank
    private String taskGroup;

    /**
     * 任务人username
     */
    @Schema(description = "任务人username")
    private List<String> taskSuperintendents;



}
