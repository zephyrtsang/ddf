package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;

import java.util.List;


/**
 * @author idea
 */
public interface WorkOrderBasicUnitDayCountService extends IService<WorkOrderBasicUnitDayCountEntity> {

    /**
     * 批量更新或插入
     * @param results 数据集
     * @param refreshAll 是否刷新所有， 当前数据集不存在旧数据会被删除
     */
    void batchUpsertByUniCode(List<WorkOrderBasicUnitDayCountEntity> results, boolean refreshAll);

    /**
     * 更新或插入
     * @param result 入参
     */
    void upsert(WorkOrderBasicUnitDayCountEntity result);

    /**
     * 通过计数器更新
     * @param workOrder 工单
     * @param productionBasicUnitId 生产基本单元
     * @param isMain 是否主资源
     */
    void updateByMac(WorkOrderEntity workOrder, Integer productionBasicUnitId, boolean isMain);

}
