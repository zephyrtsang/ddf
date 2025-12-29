package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
public class CraftProcedureProcessParameterConfigDTO {

    @Schema(description = "主键; 仅更新时使用")
    private Integer id;


    /**
     * 参数编码
     */
    @Schema(description = "参数编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String parameterCoding;

    /**
     * 参数名称
     */
    @Schema(description = "参数名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String parameterName;

    /**
     * 参数值
     */
    @Schema(description = "参数值")
    private String parameterValue;

    /**
     * 参考值上限
     */
    @Schema(description = "参考值上限")
    private Double referenceUpper;

    /**
     * 参考值下限
     */
    @Schema(description = "参考值下限")
    private Double referenceLower;

    /**
     * 设备类型名称
     */
    @Schema(description = "设备类型名称")
    private String deviceModelName;

    /**
     * 单位
     */
    @Schema(description = "单位")
    private String unit;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;
}


