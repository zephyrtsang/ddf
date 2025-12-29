package com.yelink.dfs.service.datax;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.datax.DataxSaleReturnMaterialEntity;

/**
 * @author idea
 */
@DS(DsName.METRICS)
public interface DataxSaleReturnMaterialService extends IService<DataxSaleReturnMaterialEntity> {
}
