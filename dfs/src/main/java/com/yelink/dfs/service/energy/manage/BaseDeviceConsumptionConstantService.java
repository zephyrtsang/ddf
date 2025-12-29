package com.yelink.dfs.service.energy.manage;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.energy.manage.BaseDeviceConsumptionConstantEntity;

import java.util.Date;

/**
 * 通用的 能耗实时
 * @author idea
 */
public interface BaseDeviceConsumptionConstantService<T extends BaseDeviceConsumptionConstantEntity<T>> extends IService<T> {

    Double getNewVal(Integer deviceId, Date startTime, Date endTime);
}