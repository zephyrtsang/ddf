package com.yelink.dfs.entity.attendance.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 打卡的二维码信息
 * @author shiqidi
 */
@Data
public class AttendanceQrCodeInfoDTO {
    /**
     * 工作中心类型：line, team, device
     * 详见-WorkCenterTypeEnum
     */
    @NotNull
    private String workCenterType;

    /**
     * 关联类型的id
     */
    @NotNull
    private Integer relateId;

}
