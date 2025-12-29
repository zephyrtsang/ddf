package com.yelink.dfs.open.v2.craft.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * 工序维修
 * @author idea
 */
@Data
@ToString
public class CraftProcedureMaintainVO {

    @Schema(description = "Id")
    private Integer id;

    /**
     * 关联的工艺id
     */
    @Schema(description = "工艺id")
    private Integer craftId;

    /**
     * 工艺工序关联表的主键id
     */
    @Schema(description = "工艺工序Id")
    private Integer procedureId;

    /**
     * 关联维修表ID
     */
    @Schema(description = "关联维修表ID")
    private Integer maintainId;

    /**
     * 维修方案
     */
    @Schema(description = "维修方案")
    private String maintainName;

}
