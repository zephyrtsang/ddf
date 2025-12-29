package com.yelink.dfs.open.v2.craft.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * 工序工装
 * @author idea
 */
@Data
@ToString
public class CraftProcedureAssemblyVO {

    @Schema(description = "Id")
    private Integer id;

    /**
     * 工装编号
     */
    @Schema(description = "工装编号")
    private String processAssemblyCode;

    /**
     * 工装名称
     */
    @Schema(description = "工装名称")
    private String processAssemblyName;

    /**
     * 工装类型
     */
    @Schema(description = "工装类型")
    private String processAssemblyType;

    /**
     * 工装单位
     */
    @Schema(description = "工装单位")
    private String unit;

    /**
     * 工装用量
     */
    @Schema(description = "工装用量")
    private Double number;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;


}
