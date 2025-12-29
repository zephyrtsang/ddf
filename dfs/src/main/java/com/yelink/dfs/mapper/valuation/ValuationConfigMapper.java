package com.yelink.dfs.mapper.valuation;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.valuation.ValuationConfigEntity;

/**
 * @description:
 * @author: shuang
 * @time: 2022/1/19
 */
public interface ValuationConfigMapper extends BaseMapper<ValuationConfigEntity> {

    Page<ValuationConfigEntity> pageV2(String sql, Page<Object> page);
}
