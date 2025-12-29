package com.yelink.dfs.entity.statement.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 日报导出表单
 *
 * @author sunwu
 * @Date 2022/7/1 11:32
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyExportFormVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String label;
    private String value;
    /**
     * 条件
     */
    private List<Label> timeList;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Label {
        private String label;
        private String value;
    }

    /**
     * 通用表单
     * @Deprecated 2.18.1 以后废弃该功能
     */
    @Deprecated
    public static List<DailyExportFormVO> createCommonForms() {
        List<DailyExportFormVO> list = new ArrayList<>();
        // 生产工单
        list.add(creatExportForm1());
        list.add(creatExportForm3());
        list.add(creatExportForm4());
        list.add(creatExportForm5());
        list.add(creatExportForm6());
        list.add(creatExportForm7());
        list.add(creatExportForm8());
        list.add(creatExportForm9());
        list.add(creatExportForm10());
        list.add(creatExportForm11());
        list.add(creatExportForm12());
        list.add(creatExportForm13());
        list.add(creatExportForm14());
        list.add(creatExportForm15());
        list.add(creatExportForm16());
        list.add(createExportForm17());
        list.add(createExportForm18());
        list.add(createExportForm19());
        list.add(createExportForm20());
        return list;
    }

    private static DailyExportFormVO createExportForm20() {
        return DailyExportFormVO.builder()
                .label("返工报表")
                .value("inspectReworkReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("上报日期").value("reportTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO createExportForm19() {
        return DailyExportFormVO.builder()
                .label("检测报表")
                .value("facDetectionReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("生产日期").value("productTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO createExportForm18() {
        return DailyExportFormVO.builder()
                .label("员工每日生产表")
                .value("employeeDailyProductReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("生产日期").value("productTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO createExportForm17() {
        return DailyExportFormVO.builder()
                .label("工单每日生产表")
                .value("workOrderDailyProductReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("产出时间").value("productTime").build()
                ))
                .build();
    }

    /**
     * 至美
     *  @Deprecated  2.18.1 以后废弃该功能
     */
    @Deprecated
    public static List<DailyExportFormVO> createZhiMeiForms() {
        List<DailyExportFormVO> commonForms = createCommonForms();
        // 生产工单特殊参数
        commonForms.add(creatExportForm2());
        return commonForms;
    }

    private static DailyExportFormVO creatExportForm1() {
        return DailyExportFormVO.builder()
                .label("生产工单")
                .value("productionWorkOrderReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("实际开始时间").value("actualStartTime").build(),
                        DailyExportFormVO.Label.builder().label("实际完成时间").value("actualCompletionTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO creatExportForm2() {
        return DailyExportFormVO.builder()
                .label("生产工单特殊参数")
                .value("productionWorkSpecialReq")
                .timeList(new ArrayList<>())
                .build();
    }

    private static DailyExportFormVO creatExportForm3() {
        return DailyExportFormVO.builder()
                .label("工单出入库")
                .value("workOrderInOutReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("入仓时间").value("warehousingTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO creatExportForm4() {
        return DailyExportFormVO.builder()
                .label("销售订单")
                .value("saleOrderReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("计划交货时间").value("plannedDeliveryTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO creatExportForm5() {
        return DailyExportFormVO.builder()
                .label("生产订单")
                .value("productionOrderReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("计划完成时间").value("planCompletionTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO creatExportForm6() {
        return DailyExportFormVO.builder()
                .label("生产工单异常")
                .value("productionWorkOrderErrorReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("上报时间").value("reportTime").build(),
                        DailyExportFormVO.Label.builder().label("恢复时间").value("recoveryTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO creatExportForm7() {
        return DailyExportFormVO.builder()
                .label("生产工单调机")
                .value("productionWorkMonotonerReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("调机开始时间").value("startTime").build(),
                        DailyExportFormVO.Label.builder().label("调机结束时间").value("endTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO creatExportForm8() {
        return DailyExportFormVO.builder()
                .label("作业工单")
                .value("operationOrderReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("实际开始时间").value("actualStartTime").build(),
                        DailyExportFormVO.Label.builder().label("实际完成时间").value("actualCompletionTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO creatExportForm9() {
        return DailyExportFormVO.builder()
                .label("班次")
                .value("shiftReq")
                .timeList(new ArrayList<>())
                .build();
    }

    private static DailyExportFormVO creatExportForm10() {
        return DailyExportFormVO.builder()
                .label("生产工单报工")
                .value("productionWorkOrderReportReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("上报时间").value("reportTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO creatExportForm11() {
        return DailyExportFormVO.builder()
                .label("作业工单报工")
                .value("operationOrderReportReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("上报时间").value("reportTime").build(),
                        DailyExportFormVO.Label.builder().label("更新时间").value("updateTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO creatExportForm12() {
        return DailyExportFormVO.builder()
                .label("生产工单上料记录")
                .value("productionWorkFeedReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("上料时间").value("feedTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO creatExportForm13() {
        return DailyExportFormVO.builder()
                .label("人员计件计时")
                .value("staffPieceWorkTimeReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("生产日期").value("productionTime").build()
                ))
                .build();
    }

    private static DailyExportFormVO creatExportForm14() {
        return DailyExportFormVO.builder()
                .label("车间用电")
                .value("deviceUseElectricityReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("生产日期").value("time").build()
                ))
                .build();
    }

    private static DailyExportFormVO creatExportForm15() {
        return DailyExportFormVO.builder()
                .label("产线产量")
                .value("productionLineOutputReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("生产日期").value("time").build()
                ))
                .build();
    }

    private static DailyExportFormVO creatExportForm16() {
        return DailyExportFormVO.builder()
                .label("设备运行")
                .value("deviceRunReq")
                .timeList(Arrays.asList(
                        DailyExportFormVO.Label.builder().label("生产日期").value("time").build()
                ))
                .build();
    }

}
