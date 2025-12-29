package com.yelink.dfs.entity.shift;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2023/2/10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ShiftDTO {

    /**
     * 主键
     */
    private Integer id;

    /**
     * 班次类型
     */
    private String shiftType;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 所属日期
     */
    private Date recordDate;

    /**
     * 上班时间list
     */
    private List<TimeRange> workTimeRanges;


    @Data
    @Builder
    @AllArgsConstructor
    public static class TimeRange {
        //开始时间
        private Long start;
        //结束时间
        private Long end;
    }

}
