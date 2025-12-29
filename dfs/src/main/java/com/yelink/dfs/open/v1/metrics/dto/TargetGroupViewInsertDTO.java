package com.yelink.dfs.open.v1.metrics.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 新增视图指标组
 * @author zengzhengfu
 * @Date 2021-03-08 09:44
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TargetGroupViewInsertDTO {

    /**
     * 模型id
     */
    @Schema(description = "模型id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer modelId;

    /**
     * 指标名
     */
    @Schema(description = "指标名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String targetName;

    /**
     * 指标中文名
     */
    @Schema(description = "指标中文名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String targetCnname;

    /**
     * 执行脚本
     */
    @Schema(description = "视图脚本", requiredMode = Schema.RequiredMode.REQUIRED)
    private String script;

    /**
     * 表
     */
    @Schema(description = "表结构", requiredMode = Schema.RequiredMode.REQUIRED)
    private TableViewCreateDTO tableDTO;

}
