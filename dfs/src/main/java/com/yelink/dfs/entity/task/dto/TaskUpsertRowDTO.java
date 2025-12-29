package com.yelink.dfs.entity.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 子任务
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskUpsertRowDTO  {

    /**
     * 物料
     */
    @Schema(description = "物料")
    private String materialCode;

    /**
     * 物料行
     */
    @Schema(description = "物料行Id")
    private Long materialLineId;
}
