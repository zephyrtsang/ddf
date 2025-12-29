package com.yelink.dfs.open.v2.craft.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * 工序参数
 * @author idea
 */
@Data
@ToString
public class CraftProcedureParameterVO {

    @Schema(description = "id")
    private Integer id;

    @Schema(description = "工艺id")
    private Integer craftId;

    @Schema(description = "工艺工序id")
    private Integer craftProcedureId;

    @Schema(description = "参数编码")
    private String parameterCoding;

    @Schema(description = "参数名称")
    private String parameterName;

    @Schema(description = "参数值")
    private String parameterValue;

    @Schema(description = "参考值上限")
    private Double referenceUpper;

    @Schema(description = "参考值下限")
    private Double referenceLower;


    @Schema(description = "设备模型id")
    private Integer deviceModelId;

    @Schema(description = "设备模型名称")
    private String deviceModelName;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "备注")
    private String remark;


}
