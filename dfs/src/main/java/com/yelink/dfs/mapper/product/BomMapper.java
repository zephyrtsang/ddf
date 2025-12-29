package com.yelink.dfs.mapper.product;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.open.v2.bom.dto.BomQuerySqlDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesQuerySqlDTO;
import org.springframework.stereotype.Repository;

/**
 * BomMapper
 *
 * @author zhuangweiqin
 * @Date 2021-04-06 19:38
 */
@Repository
public interface BomMapper extends BaseMapper<BomEntity> {

    Page<BomEntity> getList(String sql, Page<Object> page);
//    Page<BomEntity> getList(BomQuerySqlDTO sqlDTO, Page<Object> page);
}
