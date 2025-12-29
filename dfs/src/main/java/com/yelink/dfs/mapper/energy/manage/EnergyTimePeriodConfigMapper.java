package com.yelink.dfs.mapper.energy.manage;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.energy.manage.EnergyTimeIntervalEntity;
import com.yelink.dfs.entity.energy.manage.EnergyTimePeriodConfigEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用电时段配置表(DfsEnergyTimePeriodConfig)表数据库访问层
 *
 * @author makejava
 * @since 2022-07-05 17:01:42
 */
@Mapper
public interface EnergyTimePeriodConfigMapper extends BaseMapper<EnergyTimePeriodConfigEntity> {


    /**
     * 查询在这个生效日期日期内的数据列
     *
     * @param effectiveTimes
     * @param excludedId 要排除的id
     * @return
     */
    Integer countEffectiveTimeRecord(@Param("effectiveTimes") List<EnergyTimeIntervalEntity> effectiveTimes,
                                     @Param("excludedId") Integer excludedId);

}

