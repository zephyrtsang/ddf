package com.yelink.inner.data.access;

import lombok.Data;

/**
 * @Description: 机器手环数据
 * @Author: zengzhengfu
 * @Date: 2020/12/16
 */
@Data
public class WristbandProperties {
    private float UA;
    private float UB;
    private float UC;
    private float IA;
    private float IB;
    private float IC;
    private float PT;
    private float QT;
    private float EPT;

    /*private float Uab;
    private float Ubc;
    private float Uac;
    private float COS;
    private float Ep;
    private float EPT;
    private float VPer;
    private float LPer;
    private float CHAT;
    private float CHBT;
    private float CHCT;
    private float VHAT;
    private float VHBT;
    private float VHCT;
    private float Enow;
    private float DMD;
    private float DMDT;
    private float Eq;
    private float En;
    private float Pta;
    private float Ptb;
    private float Ptc;*/
    private Integer Status;
    /**
     * 开关机信息(0- 设备常关，1-设备常开 ，2-设备关机，3-设备开机)
     */
    private Integer switchingMachineInformation;
    /**
     * 本机开关机信息(00- 本机常关，01-本机常开 ，10-本机关机，11-本机开机 )
     */
    private String machineSwitchingInformation;
    /**
     * 设备电流通断状态(1:开  0：关)
     */
    private Integer equipmentCurrentBrokenState;
}
