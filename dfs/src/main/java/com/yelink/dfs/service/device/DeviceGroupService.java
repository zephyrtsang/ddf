package com.yelink.dfs.service.device;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.device.DeviceGroupEntity;
import com.yelink.dfs.entity.device.dto.DeviceTypeAndDeviceDTO;
import com.yelink.dfs.entity.target.dto.DeviceTypeOeeToYangzjDTO;

import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-07-08 15:54
 */
public interface DeviceGroupService extends IService<DeviceGroupEntity> {
    /**
     * 新增设备组并关联设备
     *
     * @param entity
     */
    DeviceGroupEntity saveEntity(DeviceGroupEntity entity);

    /**
     * 获取所有设备类型列表
     *
     * @return
     */
    List<DeviceTypeAndDeviceDTO> getDeviceTypeList();

    /**
     * 查询设备组列表
     *
     * @param size
     * @param current
     * @return
     */
    Page<DeviceGroupEntity> listByPage(Integer size, Integer current);

    /**
     * 修改设备组并修改关联关系
     *
     * @param entity
     * @return
     */
    DeviceGroupEntity toUpdate(DeviceGroupEntity entity);

    /**
     * 同组设备的oee对比
     *
     * @param deviceId
     * @return
     */
    List<DeviceTypeOeeToYangzjDTO> getDeviceTypeOee(String deviceId);

    /**
     * 删除记录
     *
     * @param id
     * @return
     */
    Boolean delete(Integer id);

    /**
     * 根据模型编码查询设备组列表
     * @param modelCode
     * @return
     */
    List<DeviceGroupEntity> listByModelCode(String modelCode);
}
