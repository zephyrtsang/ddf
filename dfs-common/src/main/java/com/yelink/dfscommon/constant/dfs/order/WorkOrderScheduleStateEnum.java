package com.yelink.dfscommon.constant.dfs.order;

/**
 * @Description: 工单状态枚举
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum WorkOrderScheduleStateEnum {

    /**
     * 状态编码及描述
     * 0-不可排、1-待排产、2-已排产
     */
    CREATED(0, "不可排"),
    RELEASED(1, "待排产"),
    INVESTMENT(2, "已排产"),
    PARTIALLY_SCHEDULED(5, "部分排产"),
    FINISH(3, "已完成"),
    CANCELED(4, "已取消");


    private Integer code;
    private String name;

    WorkOrderScheduleStateEnum(Integer code, String name) {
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
        for (WorkOrderScheduleStateEnum workOrderStateEnum : WorkOrderScheduleStateEnum.values()) {
            if (workOrderStateEnum.code.equals(code)) {
                return workOrderStateEnum.name;
            }
        }
        return null;
    }

    public static Integer getCodeByName(String name) {
        if (name == null) {
            return null;
        }
        for (WorkOrderScheduleStateEnum workOrderStateEnum : WorkOrderScheduleStateEnum.values()) {
            if (name.equals(workOrderStateEnum.name)) {
                return workOrderStateEnum.code;
            }
        }
        return null;
    }
}

