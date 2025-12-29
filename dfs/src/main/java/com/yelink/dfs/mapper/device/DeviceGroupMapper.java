package com.yelink.dfs.mapper.device;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.device.DeviceGroupEntity;

import java.util.List;

/**
 * DeviceGroupMapper
 *
 * @author xiong
 * @Date 2021-07-08 15:54
 */
public interface DeviceGroupMapper extends BaseMapper<DeviceGroupEntity> {

    List<DeviceGroupEntity> listByModelCode(String modelCode);
}
