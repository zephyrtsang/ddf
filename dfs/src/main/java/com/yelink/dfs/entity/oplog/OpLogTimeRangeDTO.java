package com.yelink.dfs.entity.oplog;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 操作日志时间范围选项DTO
 *
 * @author yelink
 * @version 2.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "操作日志时间范围选项")
public class OpLogTimeRangeDTO {

    /**
     * 枚举代码
     */
    @Schema(description = "枚举代码", example = "today")
    private String code;

    /**
     * 枚举名称
     */
    @Schema(description = "枚举名称", example = "今天")
    private String name;

    /**
     * 开始时间（后端计算好的）
     */
    @Schema(description = "开始时间", example = "2025-11-11 00:00:00")
    private String startTime;

    /**
     * 结束时间（后端计算好的）
     */
    @Schema(description = "结束时间", example = "2025-11-11 23:59:59")
    private String endTime;
}

