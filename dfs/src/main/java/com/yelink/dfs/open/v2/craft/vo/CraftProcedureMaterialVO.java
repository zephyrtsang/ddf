package com.yelink.dfs.open.v2.craft.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * 工序物料
 * @author idea
 */
@Data
@ToString
public class CraftProcedureMaterialVO {


    /**
     * Id
     */
    @Schema(description = "Id")
    private Integer id;

    /**
     * 工艺ID
     */
    @Schema(description = "工艺ID")
    private Integer craftId;

    /**
     * 工艺工序ID
     */
    @Schema(description = "工艺工序ID")
    private Integer procedureId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "扩展字段1")
    private String extend;

    @Schema(description = "扩展字段2")
    private String extend2;

    @Schema(description = "扩展字段3")
    private String extend3;

    @Schema(description = "扩展字段4")
    private String extend4;

    @Schema(description = "扩展字段5")
    private String extend5;

}
