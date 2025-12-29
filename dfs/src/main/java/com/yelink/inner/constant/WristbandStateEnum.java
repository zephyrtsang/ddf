package com.yelink.inner.constant;


/**
 * @Description: 机器手环告警类型
 * @Author: zhengfu
 * @Date: 2020/7/10
 */
public enum WristbandStateEnum {

    /**
     * 0-设备常关，1-设备常开，2-设备关机，3-设备开机
     */
    NORMALLY_CLOSED(0, "设备常关"),
    NORMALLY_OPENED(1, "设备常开"),
    CLOSED(2, "设备关机"),
    OPENED(3, "设备开机");


    private Integer stateCode;
    private String stateDesc;

    WristbandStateEnum(Integer stateCode, String stateDesc) {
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
    public static WristbandStateEnum getByStateCode(Integer stateCode) {
        for (WristbandStateEnum ele : WristbandStateEnum.values()) {
            if (ele.getStateCode().equals(stateCode)) {
                return ele;
            }
        }
        return null;
    }
}
