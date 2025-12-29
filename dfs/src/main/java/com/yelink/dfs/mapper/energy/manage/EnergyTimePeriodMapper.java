package com.yelink.dfs.mapper.energy.manage;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.energy.manage.EnergyTimePeriodEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用电时段表(DfsEnergyTimePeriod)表数据库访问层
 *
 * @author makejava
 * @since 2022-07-05 17:02:30
 */
@Mapper
public interface EnergyTimePeriodMapper extends BaseMapper<EnergyTimePeriodEntity> {

}

