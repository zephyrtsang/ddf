package com.yelink.inner.service.impl.kafka.junlan.consant;


/**
 * @Description: 君兰设备状态枚举（code和name对应dfs系统的设备状态code和name）
 * @Author: zhuang
 * @Date: 2022/4/2
 */
public enum JunLanDeviceStateEnum {

    // 打标机设备状态信息
    MARKING_MACHINE_RUN_STATE(1, "运行中", "0x00", "markingMachine"),
    MARKING_MACHINE_STOP_STATE(0, "停机", "0x11", "markingMachine"),

    // AOI设备状态信息
    /**
     * 一轨道 上检
     */
    FIRST_ON_TRACK_INSPECT_RUN_STATE(1, "运行中", "0", "aoiMachine"),
    FIRST_ON_TRACK_INSPECT_STOP_STATE(0, "停机", "7", "aoiMachine"),
    /**
     * 一轨道 下检
     */
    FIRST_BELOW_TRACK_INSPECT_RUN_STATE(1, "运行中", "128", "aoiMachine"),
    FIRST_BELOW_TRACK_INSPECT_STOP_STATE(0, "停机", "135", "aoiMachine"),
    /**
     * 二轨道 上检
     */
    SECOND_ON_TRACK_INSPECT_RUN_STATE(1, "运行中", "64", "aoiMachine"),
    SECOND_ON_TRACK_INSPECT_STOP_STATE(0, "停机", "71", "aoiMachine"),
    /**
     * 二轨道 下检
     */
    SECOND_BELOW_TRACK_INSPECT_RUN_STATE(1, "运行中", "192", "aoiMachine"),
    SECOND_BELOW_TRACK_INSPECT_STOP_STATE(0, "停机", "199", "aoiMachine"),

    // SPI设备状态信息
    SPI_MACHINE_RUN_STATE(1, "运行中", "0", "spiMachine"),
    SPI_MACHINE_STOP_STATE(0, "停机", "2", "spiMachine"),


    ;

    private int code;
    private String name;
    private String iotStateCode;
    private String deviceName;

    JunLanDeviceStateEnum(int code, String name, String iotStateCode, String deviceName) {
        this.code = code;
        this.name = name;
        this.iotStateCode = iotStateCode;
        this.deviceName = deviceName;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByIotStateCode(String iotStateCode, String deviceName) {
        for (JunLanDeviceStateEnum stateEnum : JunLanDeviceStateEnum.values()) {
            if (deviceName.equals(stateEnum.deviceName)
                    && iotStateCode.equals(stateEnum.iotStateCode)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static Integer getCodeByIotStateCode(String iotStateCode, String deviceName) {
        for (JunLanDeviceStateEnum stateEnum : JunLanDeviceStateEnum.values()) {
            if (deviceName.equals(stateEnum.deviceName)
                    && iotStateCode.equals(stateEnum.iotStateCode)) {
                return stateEnum.code;
            }
        }
        return null;
    }
}
