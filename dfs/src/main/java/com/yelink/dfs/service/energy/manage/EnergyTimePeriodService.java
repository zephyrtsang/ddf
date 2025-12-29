package com.yelink.dfs.service.energy.manage;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.energy.manage.EnergyTimePeriodEntity;

import java.util.List;

/**
 * 用电时段表(DfsEnergyTimePeriod)表服务接口
 *
 * @author makejava
 * @since 2022-07-05 17:02:28
 */
public interface EnergyTimePeriodService extends IService<EnergyTimePeriodEntity> {

    /**
     * 通过配置说明id 查询对应的 尖、峰、平、谷时段配置记录
     * @param configId
     * @return
     */
    List<EnergyTimePeriodEntity> listEnergyTimePeriodByConfigId(Integer configId);

}

