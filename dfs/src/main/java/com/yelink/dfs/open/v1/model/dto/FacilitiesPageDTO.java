package com.yelink.dfs.open.v1.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FacilitiesPageDTO {

    /**
     * 工位类型
     */
    @Schema(description = "工位类型")
    private String type;
    /**
     * 工位名称
     */
    @Schema(description = "工位名称（支持模糊查询）")
    private String name;
    /**
     *产线id
     */
    @Schema(description = "产线id")
    private String lineId;
    /**
     *工位编码
     */
    @Schema(description = "工位编码（支持模糊查询）")
    private String fcode;
    /**
     *工位顺序
     */
    @Schema(description = "工位顺序")
    private String orderBy;
    /**
     *工位类型名称
     */
    @Schema(description = "工位类型名称（支持模糊查询）")
    private String modelName;
    /**
     *工位类型名称
     */
    @Schema(description = "工位类型名称（精确查询）")
    private String fullModelName;
    /**
     *当前页
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     *每页显示条数
     */
    @Schema(description = "每页显示条数")
    private Integer size;
}
