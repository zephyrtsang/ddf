package com.yelink.dfs.service.target;

import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;

import java.util.Date;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/5/31
 */
public interface DeviceAutoOeeService {

    /**
     * 计算设备oee
     *
     * @param deviceEntity
     * @param now
     */
    void dealOee(DeviceEntity deviceEntity, Date now);

    /**
     * 计算设备oee
     *
     * @param targetModelEntity
     * @param deviceEntity
     * @param now
     */
    void dealOee(TargetModelEntity targetModelEntity, DeviceEntity deviceEntity, Date now);

}
