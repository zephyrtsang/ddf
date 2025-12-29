package com.yelink.dfs.constant.target;

import java.util.Objects;

/**
 * @description: 告警类型和码值
 * @author: shuang
 * @time: 2020/6/22
 */
public enum OldTargetAlarmTypeEnum {

    /**
     * 告警类型
     */
    MANUFACTURE_ALARM("100", "生产告警"),
    SAFETY_ALARM("200", "安全告警"),
    ENVIRONMENT_ALARM("300", "环境告警"),
    CAPACITY_ALARM("4001", "系统容量告警");


    private String typeCode;
    private String typeName;


    OldTargetAlarmTypeEnum(String typeCode, String typeName) {
        this.typeCode = typeCode;
        this.typeName = typeName;
    }

    public String getTypeCode() {
        return typeCode;
    }

    public String getTypeName() {
        return typeName;
    }

    public static String getNameByCode(String typeCode) {
        if (typeCode == null) {
            return null;
        }
        for (OldTargetAlarmTypeEnum stateEnum : OldTargetAlarmTypeEnum.values()) {
            if (Objects.equals(stateEnum.typeCode, typeCode)) {
                return stateEnum.typeName;
            }
        }
        return null;
    }

    public static OldTargetAlarmTypeEnum getLevelTypeByLevelCode(String typeCode) {
        for (OldTargetAlarmTypeEnum oldTargetAlarmTypeEnum : OldTargetAlarmTypeEnum.values()) {
            if (oldTargetAlarmTypeEnum.getTypeCode().equals(typeCode)) {
                return oldTargetAlarmTypeEnum;
            }
        }
        return null;
    }

}
