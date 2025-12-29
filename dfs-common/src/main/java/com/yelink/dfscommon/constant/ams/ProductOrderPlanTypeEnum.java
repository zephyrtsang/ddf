package com.yelink.dfscommon.constant.ams;


/**
 * @author xiong
 * @Date 2021/3/2 15:35
 */
public enum ProductOrderPlanTypeEnum {

    /**
     * 类型
     */
    DAY_PLANE("dayPlan", "日计划"),
    PROCEDURE_DAY_PLAN("procedureDayPlan", "工序日计划");

    private String type;
    private String typeName;


    ProductOrderPlanTypeEnum(String type, String typeName) {
        this.type = type;
        this.typeName = typeName;
    }

    public String getType() {
        return type;
    }

    public String getTypeName() {
        return typeName;
    }

}
