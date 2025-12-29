package com.yelink.dfscommon.constant.dfs.code;

import com.yelink.dfscommon.entity.CommonEnumInterface;

/**
 * 上料记录操作类型
 *
 * @author yangyang
 * @Date 2022/4/1 9:50
 */
public enum FeedStateEnum implements CommonEnumInterface {
    RELEASED(1,"生效"),
    DISABLE(2,"失效"),
    ;

    private Integer code;
    private String name;

    FeedStateEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (FeedStateEnum stateEnum : FeedStateEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static Integer getCodeByName(String name) {
        for (FeedStateEnum stateEnum : FeedStateEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }
}
