package com.yelink.dfs.open.v2.craft.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * 工序质检
 * @author idea
 */
@Data
@ToString
public class CraftProcedureDefectVO {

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
     * 关联质检表ID
     */
    @Schema(description = "关联质检表ID")
    private Integer schemeId;

    /**
     * 质检方案
     */
    @Schema(description = "质检方案")
    private String schemeName;

}
