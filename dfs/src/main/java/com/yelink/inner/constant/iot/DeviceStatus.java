package com.yelink.inner.constant.iot;

/**
 * @author shiqidi
 */

public enum DeviceStatus {
    /**
     * 在线
     */
    ONLINE(true, "onLine"),
    /**
     * 离线
     */
    OFFLINE(false, "offLine"),
    /**
     * sleep可以认为是在线的一种形式
     * 它是iot无法直接连接到设备，只能通过有无数据来判断
     * 设备推了数据过来 就标记为sleep 要是2分钟内没上报任何数据 iot就会置为离线
     */
    sleep(true, "sleep");


    private final Boolean code;
    private final String name;

    DeviceStatus(Boolean code, String name) {
        this.code = code;
        this.name = name;
    }
    public static Boolean getCodeByName(String name) {
        for (DeviceStatus status: DeviceStatus.values()) {
            if(status.name.equals(name)) {
                return  status.code;
            }
        }
        return null;
    }

}
