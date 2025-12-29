package com.yelink.dfs.open.v1.ocs.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.screen.dto.UnqualifiedSummaryDTO;
import com.yelink.dfs.entity.screen.vo.LineDirectAccessHourlyVO;
import com.yelink.dfs.entity.screen.vo.LineProductionVO;
import com.yelink.dfs.entity.screen.vo.MaterialDefectSummaryVO;
import com.yelink.dfs.entity.screen.vo.UnqualifiedVO;
import com.yelink.dfs.entity.screen.vo.WorkOrderDeviceVO;
import com.yelink.dfs.entity.screen.vo.WorkOrderProductionPlanVO;
import com.yelink.dfs.open.v1.ocs.dto.LineProductionDTO;
import com.yelink.dfs.open.v1.ocs.dto.LineProductionSelectDTO;
import com.yelink.dfs.open.v1.ocs.dto.LineUnqualifiedSelectDTO;
import com.yelink.dfs.open.v1.ocs.dto.MaintainCountSelectDTO;
import com.yelink.dfs.open.v1.ocs.dto.WorkOrderScreenListDTO;
import com.yelink.dfs.open.v1.ocs.dto.WorkOrderScreenPageDTO;
import com.yelink.dfs.open.v1.ocs.dto.WorkOrderScreenSelectDTO;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
public interface WorkOrderScreenService {

    /**
     * 查询工单任务列表
     *
     * @param selectDTO
     * @return
     */
    WorkOrderScreenListDTO getWorkOrderList(WorkOrderScreenSelectDTO selectDTO);

    /**
     * 今日达成率
     *
     * @param lineIds
     * @param lineCodes
     * @return
     */
    WorkOrderScreenPageDTO todayCompleteRate(String lineIds, String lineCodes);

    /**
     * 今日直通率
     *
     * @param lineIds
     * @param lineCodes
     * @return
     */
    WorkOrderScreenPageDTO todayThroughRate(String lineIds, String lineCodes);

    /**
     * 七日产量&直通率
     * @return
     * @param lineIds
     */
    List<WorkOrderScreenPageDTO> sevenDaysThroughRate(String lineIds);

    /**
     * 今日各产线产出
     * @return
     */
    Page<LineProductionDTO> todayLineProduction(LineProductionSelectDTO selectDTO);

    /**
     * 今日/本月各产品产出
     *
     * @param selectDTO
     * @return
     */
    Page<LineProductionDTO> productProduction(LineProductionSelectDTO selectDTO);

    /**
     * 今日不良类型分布
     *
     * @param lineIds
     * @param showCount
     * @return
     */
    List<UnqualifiedVO> todayUnqualifiedTypes(String lineIds, Integer showCount,Integer countDay,String workOrderNumber);

    /**
     * 设备生产状态组件
     *
     * @param selectDTO
     * @return
     */
    Page<WorkOrderDeviceVO> workOrderDeviceProduction(WorkOrderScreenSelectDTO selectDTO);

    /**
     * 生产计划与进度
     *
     * @param selectDTO
     * @return
     */
    Page<WorkOrderProductionPlanVO.WorkOrderInfoVO> workOrderProductionPlan(WorkOrderScreenSelectDTO selectDTO);

    /**
     * 生产产量：产线在时间段内每天的产出数
     *
     * @param selectDTO
     * @return
     */
    List<LineProductionVO> lineProduction(LineProductionSelectDTO selectDTO);

    /**
     * 不良分布
     *
     * @param selectDTO
     * @return
     */
    List<UnqualifiedVO> lineUnqualified(LineUnqualifiedSelectDTO selectDTO);

    /**
     * 最近七天的趋势-每日维修数量
     *
     * @param selectDTO
     * @return
     */
    List<JSONObject> maintainCount(MaintainCountSelectDTO selectDTO);

    /**
     * 最近七天的趋势-每日维修合格数量
     *
     * @param selectDTO
     * @return
     */
    List<JSONObject> maintainQualifiedCount(MaintainCountSelectDTO selectDTO);

    /**
     * 最近七天的趋势-每日维修报废数量
     *
     * @param selectDTO
     * @return
     */
    List<JSONObject> maintainScrapCount(MaintainCountSelectDTO selectDTO);


    /**
     * 各个产品中 各不良项的TOP5统计 + 所有不良品的TOP5统计
     * @param dto 入参
     * @return 结果
     */
    MaterialDefectSummaryVO unqualifiedSummary(UnqualifiedSummaryDTO dto);

    /**
     * 各个产线每小时直通数
     * @param dto 入参
     * @return 图表
     */
    List<LineDirectAccessHourlyVO> lineDirectAccessHourly(UnqualifiedSummaryDTO dto);
}
