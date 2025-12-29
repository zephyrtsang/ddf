package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author xiong
 * 设备oee展示对象
 * @Date 2022/6/9 11:06
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DeviceScreenInfoVO  implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 上一日数据
     */
    private Double lastValue;
    /**
     * 今日数据
     */
    private Double todayValue;
    /**
     * 时段平均数据
     */
    private Double avgValue;

    /**
     * 目标数据
     */
    private Double standardValue;

}
