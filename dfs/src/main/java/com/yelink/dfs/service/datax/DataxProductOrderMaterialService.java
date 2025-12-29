package com.yelink.dfs.service.datax;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.datax.DataxProductOrderMaterialEntity;

/**
 * @author idea
 */
@DS(DsName.METRICS)
public interface DataxProductOrderMaterialService extends IService<DataxProductOrderMaterialEntity> {
    boolean existByGridCode(String gridCode);
}
