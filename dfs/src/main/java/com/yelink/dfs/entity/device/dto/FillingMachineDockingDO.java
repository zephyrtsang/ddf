package com.yelink.dfs.entity.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @description 用于灌装机Sqlserver设备对接的实体类
 * @Date 2021/7/14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FillingMachineDockingDO {

    private String recordTime;
    private String numberSum;
    private String pt004ParticleActR;
    private String pt003ParticleActR;
    private String batchId;
    private String numberGood;
    private String productName;
    private String infeedBelt;
    private String rejectBelt;
    private String diameter;
    private String outfeedBelt;
    private String turnTable;
    private String productSpeed;
    private String doseRevolume;
    private String liquidDensity;
    private String doseVolume;

}
