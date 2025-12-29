package com.yelink.inner.constant.iot;

/**
 * @author zhuang
 * @description Iot对接的常量
 * @Date 2021/7/15
 */
public class IotConstant {

    // ##################扬子江##################
    /**
     * 东富龙灌装机
     */
    public static final String FILLING_MACHINE_DONG_FU_LONG_HISTORY = "fillingHistory";
    public static final String FILLING_MACHINE_DONG_FU_LONG_RECIPE = "fillingRecipe";
    public static final String FILLING_MACHINE_DONG_FU_LONG_ALARM = "alarm";

    /**
     * 空调系统(121--空调机组1JK21  11--空调机组1K11 124--小容量注射剂1号车间洁净区温湿度)
     */
    public static final String AIR_CONDITION_SYSTEM_TARGET_121 = "airConditionSystemTarget121";
    public static final String AIR_CONDITION_SYSTEM_TARGET_11 = "airConditionSystemTarget11";
    public static final String AIR_CONDITION_SYSTEM_TARGET_124 = "airConditionSystemTarget124";

    /**
     * iot functionType常量
     */
    public static final Integer FUNCTION_TYPE_ATTRIBUTES = 0;
    public static final Integer FUNCTION_TYPE_SERVICES = 1;
    public static final Integer FUNCTION_TYPE_EVENTS = 2;

}
