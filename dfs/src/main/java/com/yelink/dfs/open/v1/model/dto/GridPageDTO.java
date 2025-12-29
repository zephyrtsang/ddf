package com.yelink.dfs.open.v1.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class GridPageDTO {
    /**
     * 厂区id
     */
    @Schema(description = "厂区id")
    private Integer aid;
    /**
     * 车间编码
     */
    @Schema(description = "车间编码（支持模糊查询）")
    private String gcode;
    /**
     * 多个车间编码
     */
    @Schema(description = "多个车间编码")
    private List<String> gcodes;
    /**
     * 车间名称
     */
    @Schema(description = "车间名称（支持模糊查询）")
    private String gname;
    /**
     * 多个车间名称
     */
    @Schema(description = "多个车间名称")
    private List<String> gnames;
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

}
