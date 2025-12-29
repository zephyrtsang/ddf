package com.yelink.dfscommon.constant.dfs.task;


import com.yelink.dfscommon.entity.CommonEnumInterface;
import lombok.Getter;

/**
 * 任务操作日志枚举
 * @author idea
 */
public enum TaskLogOperateEnum implements CommonEnumInterface {

    /**
     *
     */
    ADD("新增"),
    UPDATE("修改"),
    ;

    @Getter
    private final String name;

    TaskLogOperateEnum(String name) {
        this.name = name;
    }

    @Override
    public String getCode() {
        return name();
    }

}



