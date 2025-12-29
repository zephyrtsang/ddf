package com.yelink.dfs.entity.attendance.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 产线当日打卡详情
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceLineVO {


    /**
     * 用户名
     */
    private String username;
    private String nickname;

    /**
     * 打卡次数
     */
    private Integer checkCount;

    /**
     * 有效时长(h), 保留两位小数
     */
    private BigDecimal durationH;

    /**
     * 工时百分比
     */
    private BigDecimal durationPercentage;

    /**
     * 今日最近一次打卡时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recentTime;

    /**
     * 今日首次打卡时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date firstTime;
}
