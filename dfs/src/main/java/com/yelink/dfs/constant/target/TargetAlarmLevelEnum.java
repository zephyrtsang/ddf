package com.yelink.dfs.constant.target;

import org.apache.commons.lang3.StringUtils;

/**
 * @description: 告警级别和码值
 * @author: shuang
 * @time: 2020/6/22
 */
public enum TargetAlarmLevelEnum {

    /**
     * 告警级别
     */
    SLIGHT_ALARM("777", "轻微告警", 1),
    COMMONLY_ALARM("888", "一般告警", 2),
    SERIOUS_ALARM("999", "严重告警", 3);


    private String levelCode;
    private String levelName;
    private Integer level;


    TargetAlarmLevelEnum(String levelCode, String levelName, Integer level) {
        this.levelCode = levelCode;
        this.levelName = levelName;
        this.level = level;
    }

    public String getLevelCode() {
        return levelCode;
    }

    public String getLevelName() {
        return levelName;
    }

    public Integer getLevel() {
        return level;
    }

    public static String getNameByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (TargetAlarmLevelEnum levelEnum : TargetAlarmLevelEnum.values()) {
            if (levelEnum.getLevelCode().equals(code)) {
                return levelEnum.getLevelName();
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        for (TargetAlarmLevelEnum levelEnum : TargetAlarmLevelEnum.values()) {
            if (name.equals(levelEnum.levelName)) {
                return levelEnum.levelCode;
            }
        }
        return null;
    }

    public static Integer getLevelByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (TargetAlarmLevelEnum levelEnum : TargetAlarmLevelEnum.values()) {
            if (code.equals(levelEnum.levelCode)) {
                return levelEnum.level;
            }
        }
        return null;
    }

    public static Integer getLevelByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        for (TargetAlarmLevelEnum levelEnum : TargetAlarmLevelEnum.values()) {
            if (name.equals(levelEnum.levelName)) {
                return levelEnum.level;
            }
        }
        return null;
    }

    public static String getCodeByLevel(Integer level) {
        if (level == null) {
            return null;
        }
        for (TargetAlarmLevelEnum levelEnum : TargetAlarmLevelEnum.values()) {
            if (level.equals(levelEnum.level)) {
                return levelEnum.levelCode;
            }
        }
        return null;
    }

    public static String getNameByLevel(Integer level) {
        if (level == null) {
            return null;
        }
        for (TargetAlarmLevelEnum levelEnum : TargetAlarmLevelEnum.values()) {
            if (level.equals(levelEnum.level)) {
                return levelEnum.levelName;
            }
        }
        return null;
    }
}
