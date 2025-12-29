package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.order.WorkOrderSubcontractEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderSubcontractCountDTO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 *
 * @author idea
 */
@Repository
public interface WorkOrderSubcontractMapper extends BaseMapper<WorkOrderSubcontractEntity> {
    /**
     * 工单计数
     * @param dto 入参
     * @return 工单的个数
     */
    Integer orderCount(@Param("dto") WorkOrderSubcontractCountDTO dto);
}
