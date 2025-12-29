package com.yelink.dfs.open.v1.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ModelPageDTO {
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     * 每页显示条数
     */
    @Schema(description = "每页显示条数")
    private Integer size;
    /**
     *模型编号
     */
    @Schema(description = "模型编号（支持模糊查询）")
    private String code;
    /**
     *模型名称
     */
    @Schema(description = "模型名称（支持模糊查询）")
    private String name;

    /**
     *精确的模型编号
     */
    @Schema(description = "精确的模型编号")
    private String preciselyCode;

    /**
     *精确的模型名称
     */
    @Schema(description = "精确的模型名称")
    private String preciselyName;
    /**
     *父id
     */
    @Schema(description = "父id")
    private Integer pid;
    /**
     *类型:area、grid、line、facility、device
     */
    @Schema(description = "类型:area、grid、line、facility、device")
    private String type;
}
