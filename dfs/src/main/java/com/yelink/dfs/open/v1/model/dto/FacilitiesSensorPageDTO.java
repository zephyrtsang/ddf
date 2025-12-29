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
public class FacilitiesSensorPageDTO {
    /**
     * 工位id
     */
    @Schema(description = "工位id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer fid;
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer size;
    /**
     * 每页显示条数
     */
    @Schema(description = "每页显示条数")
    private Integer current;
}
