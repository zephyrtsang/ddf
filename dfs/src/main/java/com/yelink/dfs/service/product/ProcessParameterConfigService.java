package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcessParameterConfigEntity;

import java.util.List;

/**
 * @author Chensn
 * @Date 2022/5/6 11:46
 */
public interface ProcessParameterConfigService extends IService<ProcessParameterConfigEntity> {

    List<ProcessParameterConfigEntity> getConfigList(Integer craftProcedureId, Integer craftId);

    boolean saveBatchConfig(List<ProcessParameterConfigEntity> configEntities);

    boolean updateBatchConfig(List<ProcessParameterConfigEntity> configEntities);

    void saveConfig(ProcessParameterConfigEntity configEntity);
}
