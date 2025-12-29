package com.yelink.dfs.mapper.supplier;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.supplier.SupplierEntity;

/**
 * SupplierMapper
 *
 * @author zhuangweiqin
 * @Date 2021-04-07 11:11
 */
public interface SupplierMapper extends BaseMapper<SupplierEntity> {

    Page<SupplierEntity> getList(String sql, Page<Object> page);
}
