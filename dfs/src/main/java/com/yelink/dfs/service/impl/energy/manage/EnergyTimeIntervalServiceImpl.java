package com.yelink.dfs.service.impl.energy.manage;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.energy.manage.EnergyTimeIntervalEntity;
import com.yelink.dfs.mapper.energy.manage.EnergyTimeIntervalMapper;
import com.yelink.dfs.service.energy.manage.EnergyTimeIntervalService;
import org.springframework.stereotype.Service;

/**
 * 时间段表(DfsEnergyTimeInterval)表服务实现类
 *
 * @author makejava
 * @since 2022-07-05 17:03:45
 */
@Service("energyTimeIntervalService")
public class EnergyTimeIntervalServiceImpl extends ServiceImpl<EnergyTimeIntervalMapper, EnergyTimeIntervalEntity> implements EnergyTimeIntervalService {

}

