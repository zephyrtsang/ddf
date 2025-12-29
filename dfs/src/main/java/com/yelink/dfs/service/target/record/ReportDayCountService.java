package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.record.ReportDayCountEntity;

import java.util.Date;
import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
public interface ReportDayCountService extends IService<ReportDayCountEntity> {

    /**
     * 新增或者更新每日报工记录
     *
     * @param workOrder
     * @param count
     * @param recordDate
     */
    void addCount(WorkOrderEntity workOrder, double count, Date recordDate);

    /**
     * 获取每日报工记录
     *
     * @param workOrder
     * @param reportLineId
     * @return
     */
    List<ReportDayCountEntity> getReportDayCountEntities(WorkOrderEntity workOrder, Integer reportLineId);

    /**
     * 根据总数计算每日完成数
     *
     * @param entities
     * @param total
     * @return
     */
    List<ReportDayCountEntity> calReportDayCount(List<ReportDayCountEntity> entities, Double total);

    void saveOrUpdateReportDayCount(List<ReportDayCountEntity> reportDayCountList, Date now, Integer reportLineId, Double finishCount);
}
