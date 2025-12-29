package com.yelink.dfs.entity.attendance.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 上下机打卡入参
 * @author shiqidi
 */
@Data
public class AttendanceScanUserDTO {

    /**
     * 扫码枪得出的用户id
     */
    @NotNull
    private Integer userId;
}
