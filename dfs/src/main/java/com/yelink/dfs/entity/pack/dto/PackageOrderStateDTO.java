package com.yelink.dfs.entity.pack.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * 包装方案过滤dto
 */
@Data
@SuperBuilder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PackageOrderStateDTO {

    /**
     * 包装工单号
     */
    private String packageOrderNumber;

    /**
     * 状态
     */
    private String states;

    /**
     * 创建开始时间
     */
    @Schema(description = "创建开始时间")
    private String startTime;

    /**
     * 创建结束时间
     */
    @Schema(description = "创建结束时间")
    private String endTime;

    /**
     * 操作员
     */
    private String operator;
}
