package com.yelink.dfs.entity.screen.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author sunwu
 * @Date 2023/8/30 15:48
 */
@Data
@Builder
@ToString
public class WorkOrderDeviceVO {

    private String workOrderNumber;

    /**
     * 工单名称
     */
    private String workOrderName;
    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 物料字段
     */
    private MaterialEntity materialFields;

    /**
     * 理论产能
     */
    private Double capacity;

    /**
     * 计划数量
     */
    private Double planQuantity;
    /**
     * 已完成数量 、产出数
     */
    private Double finishCount;
    /**
     * 今日产出数据
     */
    private Double todayFinishCount;
    /**
     * 不合格量、不良数
     */
    private Double unqualified;

    /**
     * 不良信息:工单下每个不良项的数量
     */
    private List<WorkOrderDefectQuantityVO> defectRecords;

    /**
     * 达成率=产出数/计划数
     */
    private Double finishRate;

    /**
     * 不良率=不良数/（产出数+不良数）
     */
    private Double unqualifiedRate;

    /**
     * 设备Id
     */
    private Integer deviceId;
    private String deviceCode;
    /**
     * 设备相关信息
     */
    private DeviceOeeVO deviceOeeVO;

    /**
     * 设备告警信息
     */
    private AlarmInfoVO alarmInfoVO;


    @Data
    @Builder
    public static class DeviceOeeVO {
        private String deviceCode;
        private String deviceName;
        /**
         * 设备状态
         */
        private Integer state;
        /**
         * 设备状态名称
         */
        private String stateName;
        /**
         * 设备图片
         */
        private String modelImg;
        /**
         * oee
         */
        private Double oee;
        /**
         * 产能利用率, 性能开动率
         */
        private Double performance;
        /**
         *
         * 设备利用率, 时间开动率
         */
        private Double timeEfficiency;
        /**
         * 合格率
         */
        private Double yield;
    }

    @Data
    @Builder
    public static class WorkOrderDefectQuantityVO {
        /**
         * 不良id
         */
        private Integer defectId;
        /**
         * 不良名称
         */
        private String defectName;
        /**
         * 不良数量
         */
        private Integer defectQuantity;
    }

    @Data
    @Builder
    public static class AlarmInfoVO {
        /**
         * 告警等级
         */
        private String alarmLevel;
        private String alarmLevelName;
        /**
         * 告警等级 对应的数量
         */
        private Integer alarmCount;

        private List<AlarmInfoRecordVO> alarmRecords;
    }

    @Data
    @Builder
    public static class AlarmInfoRecordVO {
        /**
         * 告警描述，
         */
        private String alarmDesc;
        /**
         * 告警时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        private Date alarmTime;
    }

}
