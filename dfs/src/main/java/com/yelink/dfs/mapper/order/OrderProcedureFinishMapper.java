package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfscommon.entity.ams.OrderProcedureFinishEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * OrderProcedureFinishMapper
 *
 * @author Chensn
 * @Date 2022-04-28 16:00
 */
public interface OrderProcedureFinishMapper extends BaseMapper<OrderProcedureFinishEntity> {

    /**
     * 根据 唯一索引 保存或更新
     *
     * @param productOrderNumber
     * @param craftProcedureId
     * @param finishSum
     */
    void saveOrUpdateRecord(@Param("productOrderNumber") String productOrderNumber,
                            @Param("craftProcedureId") Integer craftProcedureId,
                            @Param("finishSum") Double finishSum);

    void batchInsertOrUpdate(@Param("list") List<OrderProcedureFinishEntity> list);
}
