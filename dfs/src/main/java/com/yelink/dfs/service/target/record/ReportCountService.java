package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.dto.AllCountDTO;
import com.yelink.dfs.entity.model.dto.AutoCountDTO;
import com.yelink.dfs.entity.model.dto.GridCountDTO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.record.ReportCountEntity;
import com.yelink.dfs.entity.target.record.ReportDayCountEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.entity.target.record.dto.CheckReportBackDTO;
import com.yelink.dfs.entity.target.record.dto.LineOccupyDTO;
import com.yelink.dfs.entity.target.record.dto.ReportLineAuditDTO;
import com.yelink.dfscommon.dto.dfs.ReportDTO;
import com.yelink.dfscommon.entity.dfs.CheckReportDTO;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
public interface ReportCountService extends IService<ReportCountEntity> {

    /**
     * 工位看板--输入工单产量前显示采集器数量
     *
     * @param workOrderNumber
     * @param reportLineId
     * @return
     */
    AutoCountDTO getAutoCountAndDate(String workOrderNumber, Integer reportLineId, Integer lineId, Integer deviceId, Integer teamId);

    /**
     * 更新每日报工数
     *
     * @param entities
     * @return
     */
    List<ReportDayCountEntity> updateReportDayCount(List<ReportDayCountEntity> entities);

    /**
     * 看板输入产线工单产量
     *
     * @param entity
     */
    void countOutput(ReportLineEntity entity);

    /**
     * 更新工单每日产量
     *
     * @param workOrder
     * @param reportLineEntities
     * @param updateFinishCount
     * @param updateUnqualified
     */
    void updateAllWorkOrderDayCount(WorkOrderEntity workOrder, List<ReportLineEntity> reportLineEntities, boolean updateFinishCount, boolean updateUnqualified);

    /**
     * 修改产线看板数量
     *
     * @param entity
     * @return
     */
    void updateCount(ReportLineEntity entity);


    /**
     * 更新订单的进度
     * @param workOrder
     */
    void updateOrderProgress(WorkOrderEntity workOrder);

    /**
     * 处理计数器记录点（pad报工入口）
     *
     * @param entity
     * @param dto
     */
    void dealReportCountRecord(String entity, ReportDTO dto);


    /**
     * 产量数据汇总
     *
     * @return
     */
    AllCountDTO getCountSum();

    /**
     * 车间产量汇总
     *
     * @return
     */
    GridCountDTO getGridCountSum(Integer gid);

    /**
     * 产线产量汇总
     *
     * @param gid
     * @return
     */
    LinkedHashMap<String, LinkedHashMap<String, Double>> getLineCountSum(Integer gid);

    /**
     * 获取车间列表
     *
     * @return
     */
    Map<Integer, String> getGridList();

    /**
     * 插入自动报工记录
     *
     * @param entity
     * @param now
     */
    void insertAutoRecord(WorkOrderEntity entity, Date now);

    Page<ReportLineEntity> selectStoreHistory(String workOrder, String batch, Integer shiftId, Long startDate, Long endDate, Integer current, Integer size);

    /**
     * 投产前确认接口（判断制造单元是否占用）
     *
     * @param lineId 制造单元id
     * @return
     */
    LineOccupyDTO confirmReportAction(Integer lineId);

    /**
     * 报工校验
     *
     * @param reportLineEntity
     */
    CheckReportBackDTO checkReport(CheckReportDTO reportLineEntity);

    /**
     * 完工校验
     *
     * @param checkReportDTO
     * @return
     */
    CheckReportBackDTO checkFinish(CheckReportDTO checkReportDTO);


    double getFinishCount(List<ReportLineEntity> reports, Double coefficient);

    /**
     * 报工审核
     *
     * @param dtos
     */
    void audit(List<ReportLineAuditDTO> dtos, com.yelink.oplog.context.RequestContextHelper.RequestContext context);
}
