package com.yelink.dfs.constant.target;

/**
 * @description:
 * @author: zhuang
 * @create: 2021-05-27 19:07
 **/
public enum TargetParamEnum {

    /**
     * 厂区
     */
    AREA_STATE("厂区工作状态", "areaState", ""),
    /**
     * 车间
     */
    GRID_STATE("车间工作状态", "gridState", ""),
    /**
     * 产线
     */
    LINE_STATE("产线工作状态", "lineState", ""),
    LINE_RUNNING_DURATION("产线工作时长", "lineRunningDuration", ""),
    LINE_PAUSE_DURATION("产线暂停时长", "linePauseDuration", ""),
    LINE_STOP_DURATION("产线停止时长", "lineStopDuration", ""),
    LINE_COUNT("产线当天已加工数量", "lineCount", ""),
    LINE_COUNT_BY_ORDER("产线工单已加工数量", "lineCountByOrder", ""),
    LINE_UNQUALIFIED("产线不合格量", "lineUnqualified", ""),
    LINE_UNQUALIFIED_ORDER("产线工单不合格数量", "lineUnqualifiedOrder", ""),
    LINE_TIME_EFFICIENCY("产线时间利用率", "lineTimeEfficiency", ""),
    LINE_EFFICIENCY("当天工作效率", "lineEfficiency", ""),
    LINE_PERFORMANCE("产线性能利用率", "linePerformance", ""),
    LINE_YIELD("产线当天良品率", "lineYield", ""),
    LINE_YIELD_ORDER("产线工单良品率", "lineYieldOrder", ""),
    LINE_OEE("产线oee", "lineOEE", ""),
    LINE_ORDER_AVG_TIME("平均加工时长", "lineOrderAvgTime", ""),
    LINE_FINISH_RATE("工单及时交付率", "lineFinishRate", ""),
    /**
     * 工位
     */
    FAC_STATE("工位工作状态", "facState", ""),
    FAC_RUNNING_DURATION("工位工作时长", "facRunningDuration", ""),
    FAC_PAUSE_DURATION("工位暂停时长", "facPauseDuration", ""),
    FAC_STOP_DURATION("工位停止时长", "facStopDuration", ""),
    FAC_COUNT_ORDER("工位按工单的已加工数量", "facCountOrder", ""),
    FAC_COUNT("工位当天的已加工数量", "facCount", ""),
    FAC_UNQUALIFIED_ORDER("工位按工单不合格数量", "facUnqualifiedOrder", ""),
    FAC_UNQUALIFIED("工位当天的不合格数量", "facUnqualified", ""),
    FAC_O_E_E("工位当天OEE", "facOEE", ""),
    FAC_EFFICIENCY("工位当天工作效率", "facEfficiency", ""),
    FAC_PERFORMANCE("工位性能利用率", "facPerformance", ""),
    FAC_YIELD("工位合格率", "facYield", ""),
    /**
     * 设备
     */
    DEVICE_STATE("设备工作状态", "deviceState", ""),
    DEVICE_RUNNING_DURATION("设备工作时长", "deviceRunningDuration", ""),
    DEVICE_PAUSE_DURATION("设备暂停时长", "devicePauseDuration", ""),
    DEVICE_OEE("当天稼动率", "deviceOee", ""),
    DEVICE_CURRENT("设备电流", "deviceCurrent", ""),
    DEVICE_VOLTAGE("设备电压", "deviceVoltage", ""),
    DEVICE_VHT("设备谐波畸变", "deviceVht", ""),
    DIFFERENTIAL_PRESSURE_A("A级层流压差", "differentialPressureA", ""),
    WIND_SPEED_A("A级层流风速", "windSpeedA", ""),
    SAMPLING_POINT_FLOW("采样点流量", "samplingPointFlow", ""),
    SPEED("设备速度", "speed", ""),
    INTO_BOTTLE_NUMBER("灌装进瓶数量", "intoBottleNumber", ""),
    OUT_BOTTLE_NUMBER("出瓶数量", "outBottleNumber", ""),
    UNQUALIFIED_NUMBER("不合格品数量", "unqualifiedNumber", ""),
    ONLINE_PARTICLE_NUMBER("在线粒子数量", "onlineParticleNumber", ""),
    QUALIFIED_NUMBER("合格品数量", "qualifiedNumber", ""),
    ABANDONED_NUMBER("剔废数量", "abandonedNumber", ""),
    BOTTLE_WASHER_SPEED("洗瓶机速度", "bottleWasherSpeed", ""),
    CIRCULATING_WATER_PRESSURE("循环水压力", "circulatingWaterPressure", ""),
    INJECTION_WATER_PRESSURE("注射用水压力", "injectionWaterPressure", ""),
    FREEZING_WATER_PRESSURE("冷冻水压力", "freezingWaterPressure", ""),
    COOLING_WATER_PRESSURE("冷却水压力", "coolingWaterPressure", ""),

    CIRCULATING_WATER_TEMPERATURE("循环水温度", "circulatingWaterTemperature", ""),
    BOTTLE_WASHER_PRODUCTION_NUMBER("洗瓶机生产数量", "bottleWasherProductionNumber", ""),
    PREHEATING_DIFFERENTIAL_PRESSURE("预热段对洗烘压差", "preheatingDifferentialPressure", ""),
    HEATING_DIFFERENTIAL_PRESSURE("加热段对洗烘压差", "heatingDifferentialPressure", ""),
    COOLING_DIFFERENTIAL_PRESSURE("冷却段对洗烘压差", "coolingDifferentialPressure", ""),
    FILLING_DIFFERENTIAL_PRESSURE("灌装间对洗烘间压差", "fillingDifferentialPressure", ""),
    PREHEATING_TEMPERATURE("预热段温度", "preheatingTemperature", ""),
    HEATING_TEMPERATURE("加热段温度", "heatingTemperature", ""),

    COOLING_SECTION_TEMPERATURE("冷却段温度", "coolingSectionTemperature", ""),
    BELT_SPEED("传送带速度", "beltSpeed", ""),
    MESH_BELT_SPEED("网带速度", "meshBeltSpeed", ""),
    HEATING_TIME("升温时间", "heatingTime", ""),
    COOLING_TEMPERATURE("冷却温度", "coolingTemperature", ""),
    VACUUM_PRESSURE("真空压力", "vacuumPressure", ""),
    REAL_TIME_WEIGHT("实时重量", "realTimeWeight", ""),
    FILTER_DIFFERENTIAL_PRESSURE("称量罩初中高效过滤器压差", "filterDifferentialPressure", ""),

    WIND_SPEED("风速", "windSpeed", ""),
    FAN_FREQUENCY("风机频率", "fanFrequency", ""),
    IMPELLER_MOTOR_CURRENT("搅拌桨电机电流", "impellerMotorCurrent", ""),
    CHAMBER_PRESSURE_ONE("内室压力1", "chamberPressureOne", ""),
    CHAMBER_PRESSURE_TWO("内室压力2", "chamberPressureTwo", ""),
    STEAM_PRESSURE("蒸汽压力", "steamPressure", ""),
    DOOR_SEALING_PRESSURE("门密封压力", "doorSealingPressure", ""),
    PURIFIED_WATER_PRESSURE("纯化水压力", "purifiedWaterPressure", ""),

    COLOR_WATER_PRESSURE("色水检测压力", "colorWaterPressure", ""),
    HEAT_EXCHANGE_INLET("换热器入口温度", "heatExchangeInlet", ""),
    HEAT_EXCHANGE_OUT("换热器出口温度", "heatExchangeOut", ""),
    T_ONE_PRODUCT("T1产品温度", "tOneProduct", ""),
    T_TWO_PRODUCT("T2产品温度", "tTwoProduct", ""),
    T_THREE_PRODUCT("T3产品温度", "tThreeProduct", ""),
    CIRCULAT_PUMP_A_CURRENTT("循环泵A相电流", "circulatPumpACurrentt", ""),
    CIRCULAT_PUMP_B_CURRENTT("循环泵B相电流", "circulatPumpBCurrentt", ""),

    CIRCULAT_PUMP_C_CURRENTT("循环泵C相电流", "circulatPumpCCurrentt", ""),
    INDUSTRIAL_STEAM_PRESSURE("工业蒸汽压力", "industrialSteamPressure", ""),
    INDOOR_AIR_SUPPLY_PRESSURE("室内气源压力", "indoorAirSupplyPressure", ""),
    COIL_PRESSURE("盘管压力", "coilPressure", ""),
    FRONT_DOOR_SEALING_PRESSURE("前门密封压力", "frontDoorSealingPressure", ""),
    BACK_DOOR_SEALING_PRESSURE("后门密封压力", "backDoorSealingPressure", ""),
    MECHANICAL_SEAL_ONE_PRESSURE("机械密封压力1", "mechanicalSealOnePressure", ""),
    MECHANICAL_SEAL_TWO_PRESSURE("机械密封压力2", "mechanicalSealTwoPressure", ""),

    CHAMBER_TEMPERATURE("内室温度", "chamberTemperature", ""),
    FILTER_TEMPERATURE("过滤器温度", "filterTemperature", ""),
    MECHANICAL_SEAL_WATER_TANK("机械密封水箱温度", "mechanicalSealWaterTank", ""),
    CONTROL_TEMPERATURE("控制温度", "controlTemperature", ""),
    ACTIVITY_TEMPERATURE("活动温度", "activityTemperature", ""),
    DRAIN_TANK_TEMPERATURE("排水箱温度", "drainTankTemperature", ""),
    LAMP_INSPECTION_TOTAL("一次灯检总数", "lampInspectionTotal", ""),

    LAMP_INSPECTION_QUALIFIED_NUMBER("一次灯检合格数", "lampInspectionQualifiedNumber", ""),
    LAMP_INSPECTION_PEND_NUMBER("一次灯检待处理品数", "lampInspectionPendNumber", ""),
    LAMP_INSPECTION_PASS_RATE("一次灯检合格率", "lampInspectionPassRate", ""),
    TOTAL_NUMBER_OF_LEAKSL("捡漏总数", "totalNumberOfLeaksl", ""),
    UNQUALIFIED_NUMBER_OF_LEAKS("捡漏不合格数", "unqualifiedNumberOfLeaks", ""),
    QUALIFIED_NUMBER_OF_LEAKS("捡漏合格数", "qualifiedNumberOfLeaks", ""),
    DAMAGE_RATE_OF_LEAKS("捡漏破损率", "damageRateOfLeaks", ""),


    UNQUALIFIED_INSPECTION_NUMBER("不合格品检测工位检测数", "unqualifiedInspectionNumber", ""),
    TV_ONE_SCRAP_NUMBER("TV1剔废数", "tvOneScrapNumber", ""),
    TV_TWO_SCRAP_NUMBER("TV2剔废数", "tvTwoScrapNumber", ""),
    TV_THREE_SCRAP_NUMBER("TV3剔废数", "tvThreeScrapNumber", ""),
    TV_FOUR_SCRAP_NUMBER("TV4剔废数", "tvFourScrapNumber", ""),
    TV_FIVE_SCRAP_NUMBER("TV5剔废数", "tvFiveScrapNumber", ""),
    TV_SIX_SCRAP_NUMBER("TV6剔废数", "tvSixScrapNumber", ""),

    TV_SEVEN_SCRAP_NUMBER("TV7剔废数", "tvSevenScrapNumber", ""),
    TV_EIGHT_SCRAP_NUMBER("TV8剔废数", "tvEightScrapNumber", ""),
    TV_NINE_SCRAP_NUMBER("TV9剔废数", "tvNineScrapNumber", ""),
    TOTAL_NUMBER_OF_LABELS("贴标总数", "totalNumberOfLabels", ""),
    QUALIFIED_NUMBER_OF_LABELING("贴标合格数", "qualifiedNumberOfLabeling", ""),
    UNQUALIFIED_NUMBER_OF_LABELING("贴标不合格数", "unqualifiedNumberOfLabeling", ""),
    HEAT_SEALING_TEMPERATURE("热合温度", "heatSealingTemperature", ""),
    /**
     * ##################浙江LCD设备######################
     */
    COMPRESSED_AIR_PRESSURE("压缩空气压力", "compressedAirPressure", ""),
    HEATING_PLATE_TEMPERATURE("加热板温度", "heatingPlateTemperature", ""),
    BLANKING_SPEED("冲裁速度", "blankingSpeed", ""),
    T_FOUR_PRODUCT("T4产品温度", "tFourProduct", ""),
    PRODUCTION_SPEED("生产速度", "productionSpeed", ""),
    ALCOHOL_FLOW("酒精流量", "alcoholFlow", ""),
    PLASMA_ENERGY_VALUE("等离子能量值", "plasmaEnergyValue", ""),
    ACF_ATTACHMENT_TEMPERATURE("ACF贴附温度", "acfAttachmentTemperature", ""),
    ACF_ATTACHMENT_TIME("ACF贴附时间", "acfAttachmentTime", ""),
    ACF_ATTACHMENT_PRESSURE("ACF贴附压力", "acfAttachmentPressure", ""),
    PRE_PRESSURE_TEMPERATURE("预压温度", "prePressureTemperature", ""),
    PRELOADING_TIME("假压时间", "preloadingTime", ""),
    PRELOADING_PRESSURE("假压压力", "preloadingPressure", ""),
    LOCAL_PRESSURE_TEMPERATURE_ONE("本压温度1", "localPressureTemperatureOne", ""),
    INTRINSIC_PRESSURE_TIME_ONE("本压时间1", "intrinsicPressureTimeOne", ""),
    LOCAL_PRESSURE_ONE("本压压力1", "localPressureOne", ""),
    LOCAL_PRESSURE_TEMPERATURE_TWO("本压温度2", "localPressureTemperatureTwo", ""),
    INTRINSIC_PRESSURE_TIME_TWO("本压时间2", "intrinsicPressureTimeTwo", ""),
    LOCAL_PRESSURE_TWO("本压压力2", "localPressureTwo", ""),
    LOCAL_PRESSURE_TEMPERATURE_THREE("本压温度3", "localPressureTemperatureThree", ""),
    INTRINSIC_PRESSURE_TIME_THREE("本压时间3", "intrinsicPressureTimeThree", ""),
    LOCAL_PRESSURE_THREE("本压压力3", "localPressureThree", ""),
    LOCAL_PRESSURE_TEMPERATURE_FOUR("本压温度4", "localPressureTemperatureFour", ""),
    INTRINSIC_PRESSURE_TIME_FOUR("本压时间4", "intrinsicPressureTimeFour", ""),
    LOCAL_PRESSURE_FOUR("本压压力4", "localPressureFour", ""),
    COLLOID_CONCENTRATION("胶体浓度", "colloidConcentration", ""),
    VACUUM_VALUE("真空值", "vacuumValue", ""),
    PRESSURE("压力", "pressure", ""),
    NUMBER("数量", "number", ""),

    /**
     * ###############奥维斯###################
     */
    QR_CODE("条形码", "QRcode", ""),
    WEIGHT("重量", "weight", ""),

    /**
     * 工单
     */
    WORK_ORDER_PROGRESS("工单进度", "workOrderProgress", ""),
    WORK_ORDER_STATE("工单状态", "workOrderState", "");

    private String name;
    private String ename;
    private String unit;


    TargetParamEnum(String name, String ename, String unit) {
        this.name = name;
        this.ename = ename;
        this.unit = unit;
    }

    public String getName() {
        return name;
    }

    public String getEname() {
        return ename;
    }

    public String getUnit() {
        return unit;
    }

    public static TargetParamEnum getByEname(String ename) {
        for (TargetParamEnum targetParamEnum : TargetParamEnum.values()) {
            if (targetParamEnum.getEname().equals(ename)) {
                return targetParamEnum;
            }
        }
        return null;
    }
}
