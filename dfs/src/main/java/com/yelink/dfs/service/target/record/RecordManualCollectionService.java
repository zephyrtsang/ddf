package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.dto.TargetToAppDTO;
import com.yelink.dfs.entity.target.record.RecordManualCollectionEntity;

import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-05-21 19:08
 */
public interface RecordManualCollectionService extends IService<RecordManualCollectionEntity> {
    /**
     * 获取某个设备的指标记录
     *
     * @param deviceId
     * @param current
     * @param size
     * @return
     */
    Page<RecordManualCollectionEntity> getList(Integer deviceId, String workOrderNumber, Integer current, Integer size);

    /**
     * 新增某个设备的指标
     *
     * @param entity
     * @return
     */
    RecordManualCollectionEntity addTarget(RecordManualCollectionEntity entity);

    /**
     * 获取某个设备的指标详情信息
     *
     * @param id
     * @return
     */
    RecordManualCollectionEntity getTargetDetail(Integer id);

    /**
     * 修改某个设备的手动采集指标记录
     *
     * @param entity
     * @return
     */
    RecordManualCollectionEntity editById(RecordManualCollectionEntity entity);


    /**
     * 获取某个设备的批次列表
     *
     * @param deviceId
     * @param batchTime
     * @return
     */
    List<WorkOrderEntity> getBatchList(Integer deviceId, String batchTime);

    /**
     * 获取所有的采集指标（app）
     *
     * @param deviceId
     * @param current
     * @param size
     * @return
     */
    TargetToAppDTO getAllTargetList(Integer deviceId, Integer current, Integer size);

    /**
     * 通过时间和批次查询到所添加的手动采集指标的记录
     *
     * @param batch
     * @param deviceId
     * @param batchTime
     * @return
     */
    RecordManualCollectionEntity getRecord(String batch, Integer deviceId, String batchTime);


    /**
     * 获取设备得所有批次信息（提供给模糊查询使用）
     *
     * @param deviceId
     * @return
     */
    List getWorkOrderList(Integer deviceId);

    /**
     * 获取设备所有未结束/结束未超过7天的批次
     *
     * @param deviceId
     * @return
     */
    List<WorkOrderEntity> getDeviceOrder(Integer deviceId);
}
