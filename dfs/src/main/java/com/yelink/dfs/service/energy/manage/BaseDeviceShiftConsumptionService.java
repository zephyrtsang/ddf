package com.yelink.dfs.service.energy.manage;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.energy.manage.BaseDeviceShiftConsumptionEntity;
import com.yelink.dfs.entity.shift.ShiftDTO;

import java.util.List;

/**
 * 通用的 班次能耗类
 * @author idea
 */
public interface BaseDeviceShiftConsumptionService<T extends BaseDeviceShiftConsumptionEntity<T>> extends IService<T> {

    /**
     * 处理班次能耗
     *
     * @param deviceId
     * @param deviceCode
     * @param deviceName
     * @param targetName
     * @param currentEpt
     * @param shift
     */
    void dealShiftConsumption(Integer deviceId, String deviceCode, String deviceName, String targetName, Double currentEpt, ShiftDTO shift);

    /**
     * 查询当前 班次 能耗
     *
     * @param deviceCodeList
     * @return
     */
    Double getCurrentShiftConsumption(List<String> deviceCodeList);
}