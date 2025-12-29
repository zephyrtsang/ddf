package com.yelink.dfs.entity.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/1/30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceMetricsDocument {

    /**
     * 时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    /**
     * 指标key
     */
    private String key;

     /**
      * 指标value
      */
    private String val;

    /**
     * 用于标识同一条消息的所有指标
     */
    private String mid;

    /**
     * 设备id
     */
    private Integer deviceId;

    /**
     * 工单号
     */
    private String workOrderNumber;

}
