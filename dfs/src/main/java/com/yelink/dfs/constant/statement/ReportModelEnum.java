package com.yelink.dfs.constant.statement;


import java.util.Objects;

/**
 * @author sunwu
 * @Date 2023/7/4 12:00
 */
public enum ReportModelEnum {
    /**
     * 在那个模块下创建的,计划调度:order-model、生产作业:workorder-model、质量管理:qualities-manage、报表中心:statementCenter
     */
    ORDER_MODEL("order-model", "计划调度"),
    WORK_ORDER_MODEL("workorder-model", "生产作业"),
    QUALITIES_MANAGE("qualities-manage", "质量管理"),
    STATEMENT_CENTER("statementCenter", "报表中心"),
    ;

    private String code;
    private String name;

    ReportModelEnum(String code, String name) {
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
            return null;
        }
        for (ReportModelEnum stateEnum : ReportModelEnum.values()) {
            if (Objects.equals(stateEnum.code, code)) {
                return stateEnum.name;
            }
        }
        return null;
    }
}
