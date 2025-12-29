package com.yelink.dfs.mapper.datax;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.datax.DataxSaleOrderEntity;

/**
 * @author idea
 */
@DS(DsName.METRICS)
public interface DataxSaleOrderMapper extends BaseMapper<DataxSaleOrderEntity> {
}
