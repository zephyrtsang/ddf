package com.yelink.dfs.entity.screen.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/4/7 9:55
 */
@Data
public class ProductionEfficiencyVO {

    @Data
    @Builder
    public static class PersonnelOutputChange {
        @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
        private Date recordDate;
        /**
         * 打卡人数
         */
        private Long attendanceNum;
        /**
         * 产出工时
         */
        private Double outputHours;
    }

    @Data
    @Builder
    public static class WorkProductionEfficiencyVO {
        /**
         * 工单编号
         */
        private String workOrderNumber;
        private String workOrderName;
        private String lineName;
        private String materialName;

        private Double uph;
        private Double hc;
        /**
         * 打卡人数
         */
        private Long attendanceNum;

        private Double planQuantity;

        private Double finishCount;
        /**
         * 完成率
         */
        private Double completionRate;
        /**
         * 合格率
         */
        private Double passRate;
        /**
         * 当日计划数
         */
        private Double todayPlanQuantity;
        /**
         * 当日生产数
         */
        private Double todayFinishCount;
        /**
         * 产出工时, H
         */
        private Double outputHours;
        /**
         * 投入工时, H
         */
        private Double inputHours;
        /**
         * 生产效率:(产出工时/投入工时 - 1)
         */
        private Double productionEfficiency;
        /**
         * 停机时长  stop_line_hour
         */
        private Double stopDuration;
    }

}
