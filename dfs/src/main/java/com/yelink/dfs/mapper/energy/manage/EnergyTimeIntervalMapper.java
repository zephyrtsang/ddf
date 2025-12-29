package com.yelink.dfs.mapper.energy.manage;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.energy.manage.EnergyTimeIntervalEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 时间段表(DfsEnergyTimeInterval)表数据库访问层
 *
 * @author makejava
 * @since 2022-07-05 17:03:43
 */
@Mapper
public interface EnergyTimeIntervalMapper extends BaseMapper<EnergyTimeIntervalEntity> {

}

