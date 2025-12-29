package com.yelink.dfs.entity.attendance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 上下机打卡入参
 * @author shiqidi
 */
@Data
public class AttendanceCheckDTO {

    /**
     * 工单号
     */
    @NotNull
    @Schema(description = "工单编号")
    private String workOrderNumber;

    /**
     * 扫码枪得出的用户id
     */
    @Schema(description = "用户id")
    private Integer userId;


    /**
     * 工位id， 在工位机小程序的时候传
     */
    @Schema(description = "工位id")
    private Integer fid;
}
