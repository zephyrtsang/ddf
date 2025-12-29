package com.yelink.inner.constant.iot;

/**
 * @Description: 设备告警对接
 * @Author: zhengfu
 * @Date: 2020/7/10
 */
public enum DeviceAlarmEnum {

    /**
     * 设备告警对接
     */
    TV_EIGHT_FAC_FAULT("01x0161", "TV8工位故障"),
    TV_ONE_FAC_FAULT("01x0129", "TV1工位故障"),
    ;

    private String address;
    private String alarmDesc;

    DeviceAlarmEnum(String address, String alarmDesc) {
        this.address = address;
        this.alarmDesc = alarmDesc;
    }

    public String getAlarmDesc() {
        return alarmDesc;
    }

    public String getAddress() {
        return address;
    }

    public static String getAlarmDescByAddress(String address) {
        if (address == null) {
            return null;
        }
        for (DeviceAlarmEnum deviceAlarmEnum : DeviceAlarmEnum.values()) {
            if (deviceAlarmEnum.address.equals(address)) {
                return deviceAlarmEnum.alarmDesc;
            }
        }
        return null;
    }


}
