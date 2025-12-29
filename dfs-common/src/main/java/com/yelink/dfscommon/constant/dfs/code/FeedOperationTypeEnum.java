package com.yelink.dfscommon.constant.dfs.code;

import com.yelink.dfscommon.entity.CommonEnumInterface;

import java.util.ArrayList;
import java.util.List;

/**
 * 上料记录操作类型
 *
 * @author yangyang
 * @Date 2022/4/1 9:50
 */
public enum FeedOperationTypeEnum implements CommonEnumInterface {
    FEED(1,"上料"),
    UNBIND(2,"解绑"),
    REPLACE_FEED(3,"替换"),
    ;

    private Integer code;
    private String name;

    FeedOperationTypeEnum(int code, String name) {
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
        for (FeedOperationTypeEnum stateEnum : FeedOperationTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static Integer getCodeByName(String name) {
        for (FeedOperationTypeEnum stateEnum : FeedOperationTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

    public static List<Integer> getReleasedTypes(){
        List<Integer> operationTypes = new ArrayList();
        operationTypes.add(FeedOperationTypeEnum.FEED.getCode());
        operationTypes.add(FeedOperationTypeEnum.REPLACE_FEED.getCode());
        return operationTypes;
    }
}
