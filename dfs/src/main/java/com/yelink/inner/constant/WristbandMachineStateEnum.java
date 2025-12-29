package com.yelink.inner.constant;


/**
 * @Description: 机器手环告警类型
 * @Author: zhengfu
 * @Date: 2020/7/10
 */
public enum WristbandMachineStateEnum {

    /**
     * 00- 本机常关，01-本机常开 ，10-本机关机，11-本机开机
     */
    MACHINE_NORMALLY_CLOSED("00", "本机常关"),
    MACHINE_NORMALLY_OPENED("01", "本机常开"),
    MACHINE_CLOSED("10", "本机关机"),
    MACHINE_OPENED("11", "本机开机");

    private String stateCode;
    private String stateDesc;

    WristbandMachineStateEnum(String stateCode, String stateDesc) {
        this.stateCode = stateCode;
        this.stateDesc = stateDesc;
    }

    public String getStateDesc() {
        return stateDesc;
    }


    public String getStateCode() {
        return stateCode;
    }


    /**
     * 获取状态描述
     *
     * @param stateCode
     * @return
     */
    public static WristbandMachineStateEnum getByStateCode(String stateCode) {
        for (WristbandMachineStateEnum ele : WristbandMachineStateEnum.values()) {
            if (ele.getStateCode().equals(stateCode)) {
                return ele;
            }
        }
        return null;
    }
}
