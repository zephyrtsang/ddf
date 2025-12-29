package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceStateDailyEntity;
import com.yelink.dfs.entity.target.metrics.dto.DeviceStateFaultDailyDTO;
import com.yelink.dfs.open.v1.metrics.dto.DeviceStateDailySelectDTO;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-13 16:24
 */
@DS(DsName.METRICS)
public interface MetricsDeviceStateDailyService extends IService<MetricsDeviceStateDailyEntity> {

    /**
     * 保存或更新数据
     * @param entity
     */
    void saveOrUpdateDaily(MetricsDeviceStateDailyEntity entity);

    /**
     * 保存|更新 故障数量
     * @param dto 入参
     */
    void saveOrUpdateDailyFault(DeviceStateFaultDailyDTO dto);

    /**
     * 分页查询
     * @param dto
     * @return
     */
    Page<MetricsDeviceStateDailyEntity> getPage(DeviceStateDailySelectDTO dto);
}
