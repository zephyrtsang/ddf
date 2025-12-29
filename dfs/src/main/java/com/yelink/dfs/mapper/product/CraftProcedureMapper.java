package com.yelink.dfs.mapper.product;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.dto.CraftProcedureWorkOrderDTO;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * CraftProcedureMapper
 *
 * @author zhuangweiqin
 * @Date 2021-05-25 21:17
 */
@Repository
public interface CraftProcedureMapper extends BaseMapper<CraftProcedureEntity> {

    /**
     * 通过工单获取产线组
     *
     * @param workOrderNumbers
     * @return
     */
    List<CraftProcedureWorkOrderDTO> getCraftProcedureGroupByWorkOrder(List<String> workOrderNumbers);

    Page<CraftProcedureEntity> pageV2(String sql, Page<Object> page);
}
