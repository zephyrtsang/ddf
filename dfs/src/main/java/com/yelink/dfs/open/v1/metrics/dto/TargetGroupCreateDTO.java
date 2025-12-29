package com.yelink.dfs.open.v1.metrics.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 新增sql指标组
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TargetGroupCreateDTO {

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

    @Schema(description = "计算周期, 默认: 1")
    private Integer frequency;

    /**
     * 频率单位
     */
    @Schema(description = "计算周期单位, s-秒, m-分钟, h-小时; 默认: m")
    private String frequencyUnit;
    /**
     * 表
     */
    @Schema(description = "表结构", requiredMode = Schema.RequiredMode.REQUIRED)
    private TableCreateDTO tableDTO;

}
