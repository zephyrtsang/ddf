package com.yelink.dfs.open.v2.craft.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * 工序人力
 * @author idea
 */
@Data
@ToString
public class CraftProcedurePostVO {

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
     * 关联岗位表ID
     */
    @Schema(description = "关联岗位表ID")
    private Integer postId;

    /**
     * 岗位编号
     */
    @Schema(description = "岗位编号")
    private String postCode;

    /**
     * 岗位名称
     */
    @Schema(description = "岗位名称")
    private String postName;

    /**
     * 岗位级别
     */
    @Schema(description = "岗位级别")
    private String postLevel;

    /**
     * 数量
     */
    @Schema(description = "数量")
    private Integer number;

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
