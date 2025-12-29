package com.yelink.dfs.entity.device.dto;

/**
 * @author zhuang
 * @description 洗瓶机ACX160指标转换
 * @Date 2021/7/14
 */
public enum WashingMachineACX160DO {
    //生产速度
    ACX_BOTTLE_WASHER_SPEED("g_RP100_PRD_SPEED", "acxBottleWasherSpeed"),
    //注射水清洗压力
    ACX_INJECTION_WATER_PRESSURE("PT001_ACT", "acxInjectionWaterPressure"),
    //洁净空气气吹压力
    CLEAN_AIR_BLOWING_PRESSURE("PT002_ACT", "cleanAirBlowingPressure"),
    //循环水清洗压力
    ACX_CIRCULATING_WATER_PRESSURE("PT003_ACT", "acxCirculatingWaterPressure"),
    //注射水温度
    INJECTION_WATER_TEMPERATURE("TT002_ACT", "injectionWaterTemperature"),
    //循环水温度
    CIRCULATING_WATER_TEMPERATURE("TT001_ACT", "circulatingWaterTemperature"),
    ;
    private String param;
    private String ename;


    WashingMachineACX160DO(String param, String ename) {
        this.param = param;
        this.ename = ename;
    }

    public static String getEnameByParam(String param) {
        for (WashingMachineACX160DO paramEnum : WashingMachineACX160DO.values()) {
            if (paramEnum.param.equals(param)) {
                return paramEnum.ename;
            }
        }
        return null;
    }

}
