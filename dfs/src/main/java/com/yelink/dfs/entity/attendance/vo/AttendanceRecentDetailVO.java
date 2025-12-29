package com.yelink.dfs.entity.attendance.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * 员工最近打卡明细
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRecentDetailVO {

    private Integer id;

    @Schema(description = "有效时长(ms)")
    private Long duration;

    @Schema(description = "有效时长(h), 保留两位小数")
    private BigDecimal durationH;

    @Schema(description = "上机打卡时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startRecordTime;

    @Schema(description = "下机打卡时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endRecordTime;

    @Schema(description = "考勤id")
    private Integer attendanceId;

    @Schema(description = "工单号")
    private String workOrderNumber;

    @Schema(description = "打卡日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    @Schema(description = "用户id")
    private Integer userId;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "昵称")
    private String nickName;

    /**
     * 最近打卡时间显示蓝色: 今日打卡
     */
    @Schema(description = "最近打卡时间显示蓝色")
    private Boolean timeBlue;

    /**
     * 当前打卡工单显示蓝色: 工单处于投产状态
     */
    @Schema(description = "当前打卡工单显示蓝色")
    private Boolean workOrderBlue;

    public void formatDurationH(Long duration) {
        BigDecimal divisor = BigDecimal.valueOf(1000 * 60 * 60);
        this.durationH = (BigDecimal.valueOf(duration).divide(divisor, 2, RoundingMode.HALF_UP));
    }
}
