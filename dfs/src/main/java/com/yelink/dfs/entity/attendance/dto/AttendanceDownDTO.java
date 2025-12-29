package com.yelink.dfs.entity.attendance.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.Date;

/**
 * 员工打卡补卡（下班点）
 * @author shiqidi
 */
@Data
public class AttendanceDownDTO {

    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endRecordTime;

    @NotNull
    private Integer attendanceRecordId;
}
