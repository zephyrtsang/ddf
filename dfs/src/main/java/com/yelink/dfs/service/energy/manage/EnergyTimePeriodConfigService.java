package com.yelink.dfs.service.energy.manage;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.energy.manage.EnergyTimePeriodConfigEntity;
import com.yelink.dfs.entity.energy.manage.EnergyTimePeriodEntity;
import com.yelink.dfscommon.constant.EnergyTimePeriodEnum;
import com.yelink.dfscommon.utils.PageData;

import java.util.Date;
import java.util.List;

/**
 * 用电时段配置表(DfsEnergyTimePeriodConfig)表服务接口
 *
 * @author makejava
 * @since 2022-07-05 17:01:41
 */
public interface EnergyTimePeriodConfigService extends IService<EnergyTimePeriodConfigEntity> {

    /**
     * 创建用电时间段配置
     *
     * @param timePeriodConfig
     * @return
     */
    Boolean saveTimePeriodConfig(EnergyTimePeriodConfigEntity timePeriodConfig);

    /**
     * 编辑用电时间段配置
     *
     * @param timePeriodConfig
     * @return
     */
    Boolean updateTimePeriodConfig(EnergyTimePeriodConfigEntity timePeriodConfig);

    /**
     * 删除用电时间段配置
     *
     * @param timePeriodConfigId
     * @return
     */
    Boolean deleteTimePeriodConfig(Integer timePeriodConfigId);

    /**
     * 用电时间段配置列表
     *
     * @param current
     * @param size
     * @param desc
     * @return
     */
    PageData<EnergyTimePeriodConfigEntity> listTimePeriodConfig(Integer current, Integer size, String desc);

    /**
     * 通过用电时段配置说明获取下面的4个时段配置
     *
     * @param timePeriodConfigId
     * @return
     */
    List<EnergyTimePeriodEntity> timePeriodConfigDetail(Integer timePeriodConfigId);

    /**
     * 编辑尖、峰、平、谷其中一个对应的时段配置
     *
     * @param energyTimePeriod
     * @return
     */
    Boolean editTimePeriod(EnergyTimePeriodEntity energyTimePeriod);

    /**
     * 判断该时间属于 尖、峰、平、谷那个时间段
     *
     * @param recordTime
     * @return EnergyTimePeriodEnum
     */
    EnergyTimePeriodEnum judgeTimePeriod(Date recordTime);
}

