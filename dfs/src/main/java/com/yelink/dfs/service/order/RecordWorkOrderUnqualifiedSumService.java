package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedSumEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.open.v2.defect.dto.RecordWorkOrderUnqualifiedSumInsertDTO;

import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-06-08 16:20
 */
public interface RecordWorkOrderUnqualifiedSumService extends IService<RecordWorkOrderUnqualifiedSumEntity> {

    void setAdditionInfo(List<RecordWorkOrderUnqualifiedSumEntity> records, List<String> queryAddition);

    void add(RecordWorkOrderUnqualifiedSumInsertDTO dto);

    /**
     * 生成不良追溯码
     * @param workOrderEntity
     * @return
     */
    String generateDefectCode(WorkOrderEntity workOrderEntity);

    void deleteRecord(Integer id);
}
