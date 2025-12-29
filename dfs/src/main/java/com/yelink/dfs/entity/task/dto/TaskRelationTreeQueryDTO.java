package com.yelink.dfs.entity.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;


/**
 * 任务关系树查询DTO
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskRelationTreeQueryDTO {

    /**
     * 单据类型
     */
    @Schema(description = "单据类型", required = true)
    @NotBlank(message = "单据类型不能为空")
    private String orderCategory;

    /**
     * 单据编号
     */
    @Schema(description = "单据编号", required = true)
    @NotBlank(message = "单据编号不能为空")
    private String orderNumber;

    /**
     * 物料行id（可选）
     */
    @Schema(description = "物料行id，可选参数，如果不传则查询该单据下所有物料行的关系")
    private Long materialLineId;

}
