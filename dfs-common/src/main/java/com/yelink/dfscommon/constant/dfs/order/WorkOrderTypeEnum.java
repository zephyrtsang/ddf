package com.yelink.dfscommon.constant.dfs.order;


import java.util.Objects;

/**
 * @Description: 单据类型枚举
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum WorkOrderTypeEnum {

    /**
     */
    STANDARD_WORK_ORDER("standardWorkOrder", "标准工单"),
    REWORK_WORK_ORDER("reworkWorkOrder", "返工工单"),
    ;


    private String code;
    private String name;

    WorkOrderTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByCode(String code) {
        if (code == null) {
            return WorkOrderTypeEnum.STANDARD_WORK_ORDER.getName();
        }
        for (WorkOrderTypeEnum workOrderStateEnum : WorkOrderTypeEnum.values()) {
            if (Objects.equals(workOrderStateEnum.code, code)) {
                return workOrderStateEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (WorkOrderTypeEnum workOrderStateEnum : WorkOrderTypeEnum.values()) {
            if (name.equals(workOrderStateEnum.name)) {
                return workOrderStateEnum.code;
            }
        }
        return null;
    }
}
