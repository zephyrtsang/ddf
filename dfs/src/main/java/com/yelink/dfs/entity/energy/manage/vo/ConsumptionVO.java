package com.yelink.dfs.entity.energy.manage.vo;

import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * @author idea
 */
@Data
@ToString
public class ConsumptionVO {

    private Integer deviceId;
    private String deviceName;
    private String deviceCode;

    /**
     * 能耗
     */
    private Double consumption;
    /**
     * 起始/截止 能耗
     */
    private Double startConsumption;
    private Double endConsumption;

    /**
     * 时间 （日/月）
     */
    private String recordDateStr;

    /**
     * 起始/截止 时间
     */
    private Date startTime;
    private Date endTime;
}
