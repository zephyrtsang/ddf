package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.InputRecordEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/3/23
 */
public interface InputRecordService extends IService<InputRecordEntity> {

    /**
     * 通过投入记录和产线  计算投入数
     *
     * @param lineId
     * @param inputRecordEntityList
     * @return
     */
    Double getCountByList(Integer lineId, List<InputRecordEntity> inputRecordEntityList);

    /**
     * 通过工单算投入数
     *
     * @param workOrder
     * @return
     */
    Double getInputCountByWorkOrder(WorkOrderEntity workOrder);

    /**
     * 获取产线最后一条记录
     *
     * @param lineId
     * @return
     */
    InputRecordEntity getLastRecordByLineId(Integer lineId);

    /**
     * 更新投入数表，添加投入量记录
     *
     * @param entity
     */
    void updateInputRecord(WorkOrderEntity entity);
}
