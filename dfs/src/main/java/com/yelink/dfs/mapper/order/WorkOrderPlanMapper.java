package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.order.WorkOrderPlanEntity;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

/**
 * WorkOrderPlanMapper
 *
 * @author huangxiaocheng
 * @Date 2021-07-20 19:08
 */
@Repository
public interface WorkOrderPlanMapper extends BaseMapper<WorkOrderPlanEntity> {
    /**
     * 获取工单计划总数
     * @param workOrderNumber
     * @return
     */
    Double getTotalQuantityByWorkOrder(String workOrderNumber);

    /**
     * 保存或更新：如果不存在就插入一条新记录, 存在就更新
     * (依赖唯一索引)
     *
     * @param workOrderNumber
     * @param planDate
     * @param planQuantity
     * @param username
     */
    void saveOrUpdateRecord(@Param("workOrderNumber") String workOrderNumber,
                            @Param("planDate") Date planDate,
                            @Param("planQuantity") Double planQuantity,
                            @Param("username") String username,
                            @Param("createDate") Date createDate);
}
