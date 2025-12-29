package com.yelink.dfs.service.datax;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.datax.DataxSaleOrderEntity;

/**
 * @author idea
 */
@DS(DsName.METRICS)
public interface DataxSaleOrderService extends IService<DataxSaleOrderEntity> {
}
