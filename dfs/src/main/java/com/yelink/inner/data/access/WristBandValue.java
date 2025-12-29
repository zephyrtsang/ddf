package com.yelink.inner.data.access;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 机器手环数据实体类
 * @author: zengzhengfu
 * @time: 2020/6/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WristBandValue {
    private SensorValueTemplate UA;
    private SensorValueTemplate UB;
    private SensorValueTemplate UC;
    private SensorValueTemplate IA;
    private SensorValueTemplate IB;
    private SensorValueTemplate IC;
    private SensorValueTemplate PT;
    private SensorValueTemplate QT;
    private SensorValueTemplate EPT;
//    private SensorValueTemplate Uab;
//    private SensorValueTemplate Ubc;
//    private SensorValueTemplate Uac;
//    private SensorValueTemplate COS;
//    private SensorValueTemplate Ep;
//    private SensorValueTemplate VPer;
//    private SensorValueTemplate LPer;
//    private SensorValueTemplate CHAT;
//    private SensorValueTemplate CHBT;
//    private SensorValueTemplate CHCT;
//    private SensorValueTemplate VHAT;
//    private SensorValueTemplate VHBT;
//    private SensorValueTemplate VHCT;
//    private SensorValueTemplate Enow;
//    private SensorValueTemplate DMD;
//    private SensorValueTemplate DMDT;
//    private SensorValueTemplate Eq;
//    private SensorValueTemplate En;
//    private SensorValueTemplate Pta;
//    private SensorValueTemplate Ptb;
//    private SensorValueTemplate Ptc;
//    private SensorValueTemplate Status;
    /**
     * 设备电流通断状态
     */
    private SensorValueTemplate switchingMachineInformation;
    /**
     * 开关机信息
     */
    private SensorValueTemplate machineSwitchingInformation;
    /**
     * 本机开关机信息
     */
    private SensorValueTemplate equipmentCurrentBrokenState;
}
