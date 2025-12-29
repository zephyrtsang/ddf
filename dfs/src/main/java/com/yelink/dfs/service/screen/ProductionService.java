package com.yelink.dfs.service.screen;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderLineDTO;
import com.yelink.dfs.entity.screen.dto.FacilitiesBeatDTO;
import com.yelink.dfs.entity.screen.dto.LineDayDataDTO;
import com.yelink.dfs.entity.screen.dto.ProductionAlarmDTO;
import com.yelink.dfs.entity.screen.dto.ReportGradeDTO;
import com.yelink.dfs.entity.screen.dto.StateOverviewDTO;
import com.yelink.dfs.entity.screen.dto.WorkOrderListDTO;
import com.yelink.dfs.entity.screen.vo.GridCompletedVO;
import com.yelink.dfs.entity.screen.vo.UnqualifiedVO;
import com.yelink.dfs.entity.target.record.RecordLineDayUnionEntity;
import com.yelink.dfscommon.dto.YieldRecordVO;
import com.yelink.dfscommon.entity.RecordOutputEntity;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author huangxiaocheng
 * @description: 生产大屏逻辑
 * @time 2021/7/19 18:56
 */
public interface ProductionService {
    /**
     * 获取生产大屏工单信息
     *
     * @param dateIn
     * @return
     * @author huangxiaocheng
     */
    StateOverviewDTO workOrderInformation(String lineIds, Date dateIn);

    /**
     * 过滤今天之前挂起的工单
     *
     * @param workOrderList
     * @param dateIn
     */
    void filterHangUpBeforeToday(List<WorkOrderEntity> workOrderList, Date dateIn);


    /**
     * 获取车间生产大屏工单信息
     *
     * @param gridId
     * @param dateStr
     * @return
     */
    StateOverviewDTO gridWorkOrderInformation(Integer gridId, String dateStr);

    /**
     * 获取各类告警的数量
     *
     * @param lineIds 多个产线逗号分割
     * @param alarmTypes 告警类型- AlarmClassifyEnum
     * @return
     * @author huangxiaocheng
     */
    ProductionAlarmDTO getAlarmCount(String lineIds, String alarmTypes);


//    /**
//     * 获取date预计生产的工单
//     *
//     * @param lineIds
//     * @param dateIn
//     * @return
//     * @author huangxiaocheng
//     */
//    List<WorkOrderEntity> getWorkOrderInWork(List<Integer> lineIds, Date dateIn);

    /**
     * 获取正在生产的工单-预计时间有今天或者实际时间有今天的
     *
     * @return
     * @author huangxiaocheng
     */
    Page<WorkOrderEntity> getWorkOrderInWork(List<Integer> lineIds, Date dateIn, Integer current, Integer size);

    /**
     * 获取大屏定制化查询条件
     */
    LambdaQueryWrapper<WorkOrderEntity> getQueryWrapper(List<Integer> lineIds, Date dateIn);

    /**
     * 获取今天预计完成的工单列表
     *
     * @return
     * @author huangxiaocheng
     */
    List<WorkOrderEntity> getWorkOrderInPlan(String lineIds, Date date);

    /**
     * 获取正在生产的工单列表
     *
     * @param
     * @return
     */
    WorkOrderListDTO listWorkOrder(String gridIds, Integer current, Integer size);

    /**
     * 计划达成率
     *
     * @param dateIn
     * @param lineId
     * @return
     */
    List<RecordOutputEntity> getPlanRate(Date dateIn, Integer lineId);

    /**
     * 获取工单达成率
     *
     * @param dateIn
     * @param lineId
     * @return
     */
    List<RecordOutputEntity> getOrderAchieveRate(Date dateIn, Integer lineId);

    /**
     * 获取工单当天计划产能
     *
     * @param workOrderNumber
     * @param date
     * @return
     */
    Integer getPlanQuantity(String workOrderNumber, Date date);

    /**
     * 获取工单当天计划产能
     *
     * @param lineId
     * @return
     */
    Integer getPlanQuantityTotal(Integer lineId);

    /**
     * 查询每个车间下的良率&oee
     *
     * @return
     */
    Map<String, List<YieldRecordVO>> getYieldAndOee(Date dateIn, Integer gridId);

    /**
     * 近一周产量&产率
     *
     * @param lineId
     * @param time
     * @param showDay 显示多少天的数据(包括今天)
     * @return 算法：
     * 产量：该产线下工单每天上报的产量（默认需要近一周的数据）
     * 直通率 = （产量-（当前产线下所有质检工位上报的不良品数量））/产量
     */
    List<YieldRecordVO> getYieldRecord(Integer lineId, Date time, Integer showDay);


    /**
     * 车间节拍
     *
     * @return
     */
    JSONArray getGridBeat(String timeType, Date dateIn, Integer gridId);


    /**
     * 计算当天产量、良率-产量统计
     *
     * @param
     * @return
     */
    JSONObject getUnqualifiedAndFinishCountOnDay(String dateIn);

    /**
     * 获取质量检测Top
     *
     * @param lineIds
     * @return
     */
    List<UnqualifiedVO> getProductUnqualified(List<Integer> lineIds, Integer topNum);


    /**
     * 获取今日数据
     *
     * @param lineId
     * @return
     */
    Map<String, Object> getTodayData(Integer lineId);

    /**
     * 获取工序节拍列表
     *
     * @param lineId
     * @return
     */
    List<FacilitiesBeatDTO> listFacilitiesBeat(Integer lineId);

    /**
     * 获取正在生产工单
     *
     * @param lineId
     * @return
     */
    WorkOrderEntity getWorkOrderOneInWork(Integer lineId);

    /**
     * 获取产线当天数据
     *
     * @param lineId
     * @return
     */
    LineDayDataDTO getLineTodayData(Integer lineId);

    /**
     * 通过产线id获取OEE
     *
     * @param lineId
     * @param date
     * @return
     */
    Double getLineOeeByDate(Integer lineId, Date date);

    /**
     * 通过产线集合和时间范围获取oee
     *
     * @param lineIds
     * @param start
     * @param end
     * @return
     */
    List<RecordLineDayUnionEntity> getOeeByLinesAndDays(List<Integer> lineIds, String start, String end);

    /**
     * 通过产线id和时间范围获取oee
     *
     * @param lineId
     * @param start
     * @param end
     * @return
     */
    List<RecordLineDayUnionEntity> getOeeByLineIdAndDays(Integer lineId, String start, String end);

    /**
     * 获取历史(昨天之前)挂起工单数量
     *
     * @param lineId
     * @param date
     * @return
     */
    Integer handUpWorkOrderCount(Integer lineId, Date date);

    /**
     * 获取车间工单挂起数
     *  @param gridId
     * @param dateStr
     * @return
     */
    Integer gridHandUpOrderCount(Integer gridId, String dateStr);

    /**
     *
     * @param workOrderEntity
     * @return
     */
    WorkOrderLineDTO convertWoreOrderEntity(WorkOrderEntity workOrderEntity);

    /**
     * 获取指定日期之后的OEE记录
     *
     * @param lineIds
     * @param dateAfter
     * @return
     */
    List<RecordLineDayUnionEntity> getLineOeeByIdsAndDate(List<Integer> lineIds, Date dateAfter);


    /**
     * 获取七天等级产量列表
     *
     * @param lineId
     * @return
     */
    List<ReportGradeDTO> listReportGrade(Integer lineId);

    /**
     * 获取指定日期每天的产出
     *
     * @param gridId
     * @param startDate
     * @param endDate
     * @return
     */
    List<GridCompletedVO> getDaysOutputByDate(Integer gridId, Date startDate, Date endDate);

    /**
     * 能耗总览组件
     *
     * @param gridId
     * @return
     */
     Map<String, Double> overviewOfEnergyConsumption(Integer gridId);
}
