package com.yelink.dfs.entity.device.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 设备履历出参
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceResumeVO  {
    /**
     * 设备
     */
    private Integer deviceId;
    private String deviceCode;
    private String deviceName;
    /**
     * 设备分类
     */
    private Integer typeCode;
    /**
     * 设备分类名称
     */
    private String typeName;
    /**
     * 模型名称
     */
    private String modelName;

    /**
     * 设备状态，0-停机 1-运行中 2-待机 3-故障
     */
    private Integer deviceState;
    private String deviceStateName;

    /**
     * 记录日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 记录时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordTime;


    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 工单状态
     */
    private Integer workOrderState;
    private String workOrderStateName;

    /**
     * 物料
     */
    private String materialCode;
    private String materialName;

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
     * 持续时长(小时)
     */
    private BigDecimal durationH;

    /**
     * 原因
     */
    private String reason;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

}
