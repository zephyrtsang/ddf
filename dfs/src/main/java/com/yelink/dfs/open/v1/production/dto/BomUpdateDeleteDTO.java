package com.yelink.dfs.open.v1.production.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/12/31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomUpdateDeleteDTO {

    /**
     * bom单号
     */
    @Schema(description = "bom单号")
    private String bomNum;

    /**
     * bom名称
     */
    @Schema(description = "bom名称")
    private String bomName;

}
