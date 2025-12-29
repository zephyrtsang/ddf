package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.order.CustomerMaterialListEntity;

/**
 * CustomerMapper
 *
 * @author xiong
 * @Date 2021-04-06 21:00
 */
public interface CustomerMaterialListMapper extends BaseMapper<CustomerMaterialListEntity> {

    Page<CustomerMaterialListEntity> getList(String sql, Page<Object> page);
}
