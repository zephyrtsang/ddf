package com.yelink.inner.constant;


/**
 * @Description: 机器手环告警类型
 * @Author: zhengfu
 * @Date: 2020/7/10
 */
public enum WristbandMsgEnum {

    /**
     * 机器手环告警类型
     * 应用告警分类代码
     * 火灾  9999
     * 告警  8888
     * 故障  7777
     * 测试  2222
     * 离线  0000
     * 心跳  1111
     */
    FIRE_ALARM("9999", "火灾告警"),
    IA_UPPER_LIMIT("8888", "A相电流超过上限"),
    IA_LOWER_LIMIT("8888", "A相电流低于下限"),
    IB_UPPER_LIMIT("8888", "B相电流超过上限"),
    IB_LOWER_LIMIT("8888", "B相电流低于下限"),
    IC_UPPER_LIMIT("8888", "C相电流超过上限"),
    IC_LOWER_LIMIT("8888", "C相电流低于下限"),

    ERROR_ALARM("7777", "故障告警"),
    TEST_ALARM("2222", "测试告警"),
    NORMAL_ALARM("1111", "正常待机/心跳"),
    NORMAL_REPORT("6666", "正常数据上报");


    private String alarmCode;
    private String alarmDesc;

    WristbandMsgEnum(String alarmCode, String alarmDesc) {
        this.alarmCode = alarmCode;
        this.alarmDesc = alarmDesc;
    }

    public String getAlarmDesc() {
        return alarmDesc;
    }


    public String getAlarmCode() {
        return alarmCode;
    }


    /**
     * 通过告警code获取告警分类
     *
     * @param alarmCode
     * @return
     */
    public static WristbandMsgEnum getByAlarmCode(String alarmCode) {
        for (WristbandMsgEnum ele : WristbandMsgEnum.values()) {
            if (ele.getAlarmCode().equals(alarmCode)) {
                return ele;
            }
        }
        return null;
    }
}
