package com.yelink.dfscommon.constant.dfs.pack;

import com.yelink.dfscommon.entity.CommonEnumInterface;

/**
 * @Description: 包装工单状态枚举
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum PackageOrderStateEnum implements CommonEnumInterface {

    /**
     * 状态编码及描述
     * 1-创建、2-生效、3-包装、4-挂起、5-完成、6-关闭、7-取消
     */
    CREATED(1, "创建"),
    RELEASED(2, "生效"),
    PACKAGING(3, "包装"),
    HANG_UP(4, "挂起"),
    FINISHED(5, "完成"),
    CLOSED(6, "关闭"),
    CANCELED(7, "取消");


    private Integer code;
    private String name;

    PackageOrderStateEnum(Integer code, String name) {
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
        for (PackageOrderStateEnum stateEnum : PackageOrderStateEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static Integer getCodeByName(String name) {
        if(name == null){
            return null;
        }
        for (PackageOrderStateEnum stateEnum : PackageOrderStateEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }
}

