package com.yelink.dfs.open.v2.unit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/9/23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UnitDTO {

    /**
     * 名称
     */
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /**
     * 当前页
     */
    @Schema(description = "当前页", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer current;

    /**
     * 每页显示条数
     */
    @Schema(description = "每页显示条数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer size;


}
