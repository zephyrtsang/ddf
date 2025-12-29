package com.yelink.dfs.entity.attendance.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotNull;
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
public class AttendanceLineDTO {

    /**
     * 产线id
     */
    @NotNull
    private Integer lineId;

    /**
     * 今日最近一次打卡时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    private String sort;

    private Boolean descSort;

    /**
     * 已打卡, 不填不过滤打卡状态
     */
    private Boolean check;

    public enum Sort {
        /**
         * 打卡次数
         */
        COUNT("checkCount"),
        /**
         * 工时
         */
        DURATION("durationH"),
        /**
         * 最近时间
         */
        RECENT("recentTime")
        ;
        public final String code;

        Sort(String code) {
            this.code = code;
        }

        public static Sort getByCode(String code) {
            for(Sort s:Sort.values()) {
                if(s.code.equals(code)) {
                    return s;
                }
            }
            return null;
        }
    }
}
