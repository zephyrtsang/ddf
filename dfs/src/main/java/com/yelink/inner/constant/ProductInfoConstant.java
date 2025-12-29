package com.yelink.inner.constant;

/**
 * @description: 设备相关信息定义
 * @author: shuang
 * @time: 2020/8/12
 */
public class ProductInfoConstant {

    //由于电信iot平台没有productid的存在 ，所以应用对平台每个设备定义一个唯一不重复的id
    //编码规则为设备型号，如果设备型号重复，后面加上一个数字即可

    public static final String SITEWELL_GS517L_PRODUCT_ID = "GS517L";

    public static final String ACREL_FIRM_LORA_THR_PRODUCT_ID = "ARCM300-Z-2G";

    public static final String ACREL_FIRM_LORA_SIN_PRODUCT_ID = "ARCM300D-Z-2G";

    public static final String YELINK_ELECTRIC_PRODUCT_ID = "YL-DTU001LRA";

    public static final String YELINK_HUMITURE_PRODUCT_ID = "YL-THS001LRA";

    public static final String YELINK_WATER_LEVEL_PRODUCT_ID = "YL-LT10A";

    public static final String YELINK_WATER_PRESS_PRODUCT_ID = "YL-LT20A";

    public static final String YELINK_COUNTER_PRODUCT_ID = "YL-CTR001LRA";

    public static final String YELINK_WRISTBAND = "YL-MCD001LRA";

    public static final String YELINK_INTEGRATED_CUBICLE_BOARD = "IMB001";

    public static final String COMMAND_DEFAULT = "CommandDefault";

}
