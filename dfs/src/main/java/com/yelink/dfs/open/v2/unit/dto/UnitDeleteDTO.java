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
 * @Date: 2024/12/31
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UnitDeleteDTO {

    /**
     * 单位名称
     */
    @Schema(description = "单位名称")
    private String name;

    /**
     * 码值
     */
    @Schema(description = "码值")
    private String code;

}
