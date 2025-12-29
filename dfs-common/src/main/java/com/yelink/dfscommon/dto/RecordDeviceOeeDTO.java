package com.yelink.dfscommon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * RecordDeviceOeeEntity
 *
 * @author sunwu
 * @Date 2022/7/15 9:01
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RecordDeviceOeeDTO {
    /**
     * 记录id
     */
    private Integer id;

    /**
     * 设备id
     */
    private Integer deviceId;

    /**
     * 理论生产速度
     */
    private Double theoreticalSpeed;

    /**
     * 生产数量
     */
    private Double amount;

    /**
     * 不合格量
     */
    private Double unqualified;

    /**
     * 开动时长（小时）
     */
    private Double runTime;

    /**
     * 负荷时长（小时）
     */
    private Double loadTime;

    /**
     * 合格率
     */
    private Double yield;

    /**
     * 性能开动率
     */
    private Double performance;

    /**
     * 时间开动率
     */
    private Double timeEfficiency;

    /**
     * OEE
     */
    private Double oee;

    /**
     * 日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    private Date updateTime;
}
