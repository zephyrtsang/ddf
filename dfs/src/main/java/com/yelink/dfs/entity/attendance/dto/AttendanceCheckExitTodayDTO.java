package com.yelink.dfs.entity.attendance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 上下机打卡入参
 * @author shiqidi
 */
@Data
public class AttendanceCheckExitTodayDTO {

    /**
     * 工单号
     */
    @NotNull
    @Schema(description = "工单编号")
    private String workOrderNumber;

}
