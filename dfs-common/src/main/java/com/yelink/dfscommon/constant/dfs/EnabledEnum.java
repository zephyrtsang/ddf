package com.yelink.dfscommon.constant.dfs;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * boolean返回是否的枚举类
 *
 * @author shuang
 */
public enum EnabledEnum {
    /**
     *
     */
    ENABLE("enable", true, "已启用"),
    DISABLE("disable", false, "已禁用");
    private String code;
    private boolean enabled;
    private String name;

    @JsonCreator
    public static EnabledEnum codeFind(String code) {
        for (EnabledEnum e : EnabledEnum.values()) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        return null;
    }

    EnabledEnum(String code, boolean enabled, String name) {
        this.code = code;
        this.enabled = enabled;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean getEnabled() {
        return enabled;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static String getNameByCode(String code) {
        if (code == null) {
            return null;
        }
        for (EnabledEnum enabledEnum : EnabledEnum.values()) {
            if (enabledEnum.code.equals(code)) {
                return enabledEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        if(name == null){
            return null;
        }
        for (EnabledEnum enabledEnum : EnabledEnum.values()) {
            if (enabledEnum.name.equals(name)) {
                return enabledEnum.name;
            }
        }
        return null;
    }


    public static boolean getEnabledByCode(String code) {
        if(code == null){
            return false;
        }
        for (EnabledEnum enabledEnum : EnabledEnum.values()) {
            if (enabledEnum.code.equals(code)) {
                return enabledEnum.enabled;
            }
        }
        return false;
    }
}
