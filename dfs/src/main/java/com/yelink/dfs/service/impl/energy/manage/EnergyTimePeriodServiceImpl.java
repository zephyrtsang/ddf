package com.yelink.dfs.service.impl.energy.manage;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.energy.manage.EnergyTimePeriodEntity;
import com.yelink.dfs.mapper.energy.manage.EnergyTimePeriodMapper;
import com.yelink.dfs.service.energy.manage.EnergyTimePeriodService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用电时段表(DfsEnergyTimePeriod)表服务实现类
 *
 * @author makejava
 * @since 2022-07-05 17:02:31
 */
@Service("energyTimePeriodService")
public class EnergyTimePeriodServiceImpl extends ServiceImpl<EnergyTimePeriodMapper, EnergyTimePeriodEntity> implements EnergyTimePeriodService {

    @Override
    public List<EnergyTimePeriodEntity> listEnergyTimePeriodByConfigId(Integer configId) {
        return this.lambdaQuery()
                .eq(EnergyTimePeriodEntity::getConfigId, configId)
                .list();
    }
}

