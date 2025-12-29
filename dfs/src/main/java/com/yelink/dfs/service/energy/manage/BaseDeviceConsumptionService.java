package com.yelink.dfs.service.energy.manage;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.energy.manage.BaseDeviceConsumptionEntity;
import com.yelink.dfs.entity.energy.manage.dto.ConsumptionPageDTO;

/**
 * 通用的 能耗
 * @author idea
 */
public interface BaseDeviceConsumptionService<T extends BaseDeviceConsumptionEntity<T>> extends IService<T> {

    Page<T> consumptionPage(ConsumptionPageDTO dto);
}