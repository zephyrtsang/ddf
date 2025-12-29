package com.yelink.dfs.open.v1.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ProductionLinePageDTO {

    /**
     * 产线编码
     */
    @Schema(description = "产线编码（支持模糊查询）")
    private String name;

    /**
     * 产线全量编码
     */
    @Schema(description = "产线全量编码（精准查询）")
    private String fullCode;
    /**
     * 产线编码
     */
    @Schema(description = "产线编码（支持模糊查询）")
    private String code;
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
     * 产线类型名称
     */
    @Schema(description = "产线类型名称（支持模糊查询）")
    private String modelName;

    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    private Integer workCenterId;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称（支持模糊查询）")
    private String workCenterName;
}
