package com.yelink.dfs.metrics.config;

public interface MetricsRemark {


    String PRODUCE_QUANTITY = "周期内，新增完成数";

    String INPUT_QUANTITY = "周期内，新增投入数";

    String UNQUALIFIED_QUANTITY = """
情况1：工单上报工不良数；
情况2：质检工位机（工单）上报不良品的数量；
情况3：质检工位机（单品）上报不良品的数量（根据单品码去重）；
根据优先级：情况1>情况2>情况3
    """;

    String DIRECT_ACCESS_QUANTITY = "没有被标记为首次不良的成品数量";
    String WORKING_PEOPLE_QUANTITY = "按工单报工的人员数量计算/打卡到工单的人员计数";
    String UNQUALIFIED_RECORD_ITEM_QUANTITY = "不良项的记录数(流水码不去重)";


    String THEORY_HOUR = "1/标准产能，单位为(时)";
    String THEORY_HOUR_PER = "1/标准人效，单位为(人*时)";

    String PLAN_THEORY_HOUR = "单件标准工时*计划周期内的工单计划数，单位为(时)";
    String PLAN_THEORY_HOUR_PER = "人均单件标准工时*计划周期内的工单计划数，单位为(人*时))";


    String PRODUCT_HOUR = "完成数/标准产能，单位为(时)";
    String PRODUCT_HOUR_PER = "完成数/人均标准产能，单位为(人*时))";


    String HUMAN_WORKING_HOUR = "人员打卡的时间求和";
    String DEVICE_WORKING_HOUR = "设备的资源分配时间求和";
    String LINE_WORKING_HOUR = "产线有工单投产的总时长（多工单的时间段去重）";
    String TEAM_WORKING_HOUR = "班组有工单投产的总时长（多工单的时间段去重）";

    String HUMAN_EFFICIENCY_RATE = "产出标准工时/人员投入工时";
    String DEVICE_EFFICIENCY_RATE = "产出标准工时/设备投入工时";
    String LINE_EFFICIENCY_RATE = "产出标准工时/产线投入工时";
    String TEAM_EFFICIENCY_RATE = "产出标准工时/班组投入工时";


    String REPAIR_QUANTITY = "工单中维修的数量";
    String REPAIR_SCRAP_QUANTITY = "维修中结果报废的数量";
    String REPAIR_QUALIFIED_QUANTITY = "维修中结果合格的数量(流水码去重)";

    String ALARM_COUNT = "告警次数计数";
    String ALARM_DEAL_DURATION_H = "告警处理时长求和";
    String ALARM_RECOVER_DURATION_H = "告警故障时长求和";


    String QUALIFIED_RATE = "合格数/（合格数+不良数）";
    String UNQUALIFIED_RATE = "不良数/（合格数+不良数）";
    String DIRECT_ACCESS_RATE = "直通数/(完成数+维修报废数)";
    String PLAN_ACHIEVEMENT_RATE = "完成数/计划数";

    String TOTAL_PLAN_QUANTITY = "工单总计划数";
    String TOTAL_FINISH_QUANTITY = "工单总产出数";
    String TOTAL_ACHIEVEMENT_RATE = "工单完成数/工单计划数";
    String TOTAL_UNQUALIFIED_QUANTITY = "工单上记录的不良数";
    String TOTAL_UNQUALIFIED_RECORD_QUANTITY = "工单上不良项的记录数";
    String TOTAL_QUALIFIED_RATE = "工单完成数/(工单完成数+工单不良数)";





}
