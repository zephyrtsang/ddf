package com.yelink.dfs.mapper.manufacture;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.supplier.SupplierMaterialEntity;
import org.springframework.stereotype.Repository;

/**
 * ProductionLineMapper
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:15
 */
@Repository
public interface ProductionLineMapper extends BaseMapper<ProductionLineEntity> {

    Page<ProductionLineEntity> getList(String sql, Page<Object> page);
}
