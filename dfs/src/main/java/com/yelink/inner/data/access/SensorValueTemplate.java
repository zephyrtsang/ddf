package com.yelink.inner.data.access;

import com.yelink.dfs.constant.sensor.SensorParamEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 设备单个值得模板
 * @author: shuang
 * @time: 2020/6/19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SensorValueTemplate {
    private String name;
    private String ename;
    private String value;
    private String unit;
    private String batch;
    /**
     * 生成指标时，排序用
     * 需要iot一批指标中最小频率指标，并保存达到一半频率时的内容
     */
    private Long frequency;

    public SensorValueTemplate(String name, String ename, String value, String unit) {
        this.name = name;
        this.ename = ename;
        this.value = value;
        this.unit = unit;
    }

    public SensorValueTemplate(SensorParamEnum sensorParamEnumm, String value) {
        this.name = sensorParamEnumm.getName();
        this.ename = sensorParamEnumm.getEname();
        this.unit = sensorParamEnumm.getUnit();
        this.value = value;
    }

    public SensorValueTemplate(SensorParamEnum targetParamEnum, String value, String batch) {
        this.name = targetParamEnum.getName();
        this.ename = targetParamEnum.getEname();
        this.unit = targetParamEnum.getUnit();
        this.value = value;
        this.batch = batch;
    }
}
