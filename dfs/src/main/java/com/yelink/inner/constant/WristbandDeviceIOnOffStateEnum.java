package com.yelink.inner.constant;


/**
 * @Description: 机器手环设备电流通用状态
 * @Author: zhengfu
 * @Date: 2020/7/10
 */
public enum WristbandDeviceIOnOffStateEnum {

    /**
     * 1:开  0：关
     */
    CLOSED(0, "关"),
    OPENED(1, "开");

    private Integer stateCode;
    private String stateDesc;

    WristbandDeviceIOnOffStateEnum(Integer stateCode, String stateDesc) {
        this.stateCode = stateCode;
        this.stateDesc = stateDesc;
    }

    public String getStateDesc() {
        return stateDesc;
    }


    public Integer getStateCode() {
        return stateCode;
    }


    /**
     * 获取状态描述
     *
     * @param stateCode
     * @return
     */
    public static WristbandDeviceIOnOffStateEnum getByStateCode(Integer stateCode) {
        for (WristbandDeviceIOnOffStateEnum ele : WristbandDeviceIOnOffStateEnum.values()) {
            if (ele.getStateCode().equals(stateCode)) {
                return ele;
            }
        }
        return null;
    }
}
