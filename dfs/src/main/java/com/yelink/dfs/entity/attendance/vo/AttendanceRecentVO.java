package com.yelink.dfs.entity.attendance.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 最近打卡时间
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRecentVO {

    private Integer lineId;
    /**
     * 产线名称
     */
    private String lineName;

    /**
     * 工单号集合
     */
    private List<String> workOrderNumbers;

    /**
     * 投产工单号集合
     */
    private List<String> investmentWorkOrderNumbers;


    /**
     * 今日打卡人数
     */
    private Long todayManCount;

    /**
     * 昨日打卡人数
     */
    private Long yesterdayManCount;

    private List<AttendanceRecentDetailVO> details;

}
