package com.yelink.dfs.open.v1.sensor.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhenghengqiu
 * @Date 2022/10/19 9:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SensorRecordDTO {

    /**
     * 采集器eui
     */
    @Schema(description = "采集器eui")
    @TableField(value = "eui")
    private String eui;

    /**
     * 接收时间
     */
    @Schema(description = "接收时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 初始上报数据
     */
    @Schema(description = "初始上报数据")
    @TableField(value = "init_sensor_value")
    private String initSensorValue;
}
