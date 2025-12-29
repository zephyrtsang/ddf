package com.yelink.dfs.mapper.product;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.product.CraftEntity;
import org.springframework.stereotype.Repository;

/**
 * CraftMapper
 *
 * @author zengzhengfu
 * @Date 2021-03-08 09:30
 */
@Repository
public interface CraftMapper extends BaseMapper<CraftEntity> {

    Page<CraftEntity> pageV2(String sql, Page<Object> page);

}
