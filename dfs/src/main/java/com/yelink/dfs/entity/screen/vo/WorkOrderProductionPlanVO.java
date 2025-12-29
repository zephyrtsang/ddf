package com.yelink.dfs.entity.screen.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/8/30 15:48
 */
@Data
@Builder
@ToString
public class WorkOrderProductionPlanVO {

    @Data
    @Builder
    public static class LineProductionQuantityVO {
        /**
         * 产线需要生产工单数
         */
        private Double needOrderQuantity;
        /**
         * 产线计划生产工单数量
         */
        private Double planOrderQuantity;
        /**
         * 产线实际生产工单数量
         */
        private Double actualOrderQuantity;
        /**
         * 产线完成工单数
         */
        private Double finishedOrderQuantity;
    }

    @Data
    @Builder
    public static class WorkOrderInfoVO {
        private Integer lineId;
        private String lineCode;
        private String lineName;

        private Integer workOrderId;
        private String workOrderNumber;
        private String workOrderName;
        private Integer state;
        private String stateName;
        /**
         * 开始时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date startDate;
        /**
         * 截止时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date endDate;
        /**
         * 实际开始时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date actualStartDate;
        /**
         * 实际结束时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date actualEndDate;

        /**
         * 工单合格率
         */
        private Double passRate;
        /**
         * 工单完成率=产出数/计划数
         */
        private Double finishRate;

        /**
         * 物料编号
         */
        private String materialCode;
        private String materialName;
        /**
         * 工单计划数
         */
        private Double planQuantity;
        private Double unqualified;
        /**
         * 工单产出数
         */
        private Double finishCount;
    }

}
