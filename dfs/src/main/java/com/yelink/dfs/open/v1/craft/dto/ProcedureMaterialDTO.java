package com.yelink.dfs.open.v1.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-05-25 21:18
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureMaterialDTO {

    /**
     * 工艺ID
     */
    @Schema(description = "工艺ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer craftId;

    /**
     * 工序ID
     */
    @Schema(description = "工艺工序ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer procedureId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String materialName;

    /**
     * 用量
     */
    @Schema(description = "用量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double number;

    /**
     * 单位
     */
    @Schema(description = "单位", requiredMode = Schema.RequiredMode.REQUIRED)
    private String unit;

    /**
     * 工序物料扩展字段
     */
    @Schema(description = "工序物料扩展字段")
    private String extend;

}
