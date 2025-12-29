package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.order.RecordWorkOrderResumeEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderResumeLastDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工单履历
 * @author shiqidi
 */
public interface RecordWorkOrderResumeMapper extends BaseMapper<RecordWorkOrderResumeEntity> {

    /**
     * 批量查各个工单最近一条数据
     * @param workOrderNumbers 工单号
     * @return 各个工单最近一条数据
     */
    List<RecordWorkOrderResumeEntity> batchQueryLast(List<String> workOrderNumbers);

    /**
     * 根据条件查工单履历  按工单分组分组中 最新的一条数据
     * @param dto
     * @return
     */
    List<RecordWorkOrderResumeEntity> groupLastByCondition(@Param("dto") WorkOrderResumeLastDTO dto);
}
