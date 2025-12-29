package com.yelink.dfs.constant.target;

/**
 * @author Shawn
 * @description: 特殊指标
 * @time 2021/6/30 11:54
 */
public enum TargetSpecialEnum {
    /**
     *
     */
    POTTING_YIELD("灌封得率", "pottingYield"),
    LIGHT_INSPECTION_RATE("灯检得率", "lightInspectionRate"),
    FINISHED_PRODUCT_YIELD("成品得率", "finishedProductYield"),
    LAMP_SERIOUS_DEFECT_RATE("灯检严重缺陷率", "lampSeriousDefectRate"),
    LAMP_GENERAL_DEFECT_RATE("灯检一般缺陷率", "lampGeneralDefectRate"),
    LAMP_IMPURITIES_QUALIFICATION("灯检可见异物合格率", "lampImpuritiesQualification"),
    POTTING_AVERAGE_AMOUNT("灌封平均装量", "pottingAverageAmount"),
    BURNT_HEAD("焦头", "burntHead"),
    SEAL("封口", "seal"),
    MALFORMED_BOTTLE("畸形瓶", "malformedBottle"),
    STONE("结石", "stone"),
    BUBBLE_LINE("气泡线", "bubbleLine");


    TargetSpecialEnum(String name, String ename) {
        this.name = name;
        this.ename = ename;
    }

    private String name;
    private String ename;

    public String getName() {
        return name;
    }

    public String getEname() {
        return ename;
    }

}
