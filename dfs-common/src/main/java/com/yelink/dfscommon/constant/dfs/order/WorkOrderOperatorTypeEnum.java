package com.yelink.dfscommon.constant.dfs.order;


/**
 * @Description: 工单操作员类型
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum WorkOrderOperatorTypeEnum {

    /**
     */
    INPUT("input", "投产类型"),
    ;


    private String code;
    private String name;

    WorkOrderOperatorTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }


    public static String getCodeByName(String name) {
        for (WorkOrderOperatorTypeEnum workOrderStateEnum : WorkOrderOperatorTypeEnum.values()) {
            if (name.equals(workOrderStateEnum.name)) {
                return workOrderStateEnum.code;
            }
        }
        return null;
    }
}
