package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfscommon.entity.dfs.MaterialProcessAssemblyEntity;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-19 16:35
 */
public interface MaterialProcessAssemblyService extends IService<MaterialProcessAssemblyEntity> {

    void save(MaterialEntity materialEntity);
}
