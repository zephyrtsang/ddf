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
public class MetricsDocument {

    /**
     * 设备id
     */
    private Integer deviceId;

    /**
     * 指标值
     */
    private String dataVal;

    /**
     * 时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    /**
     * 批次号
     */
    private String batch;

}
