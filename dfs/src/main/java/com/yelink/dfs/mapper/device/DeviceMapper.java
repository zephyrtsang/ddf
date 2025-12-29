package com.yelink.dfs.mapper.device;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.model.FacSensorEntity;
import com.yelink.dfs.entity.model.FacUserEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * DeviceMapper
 *
 * @author zengzhengfu
 * @Date 2021-03-03 14:52
 */
@Repository
public interface DeviceMapper extends BaseMapper<DeviceEntity> {
    /**
     * 通过fid拿到信息
     *
     * @param fid
     * @return
     */
    List<DeviceEntity> getlistByFid(Integer fid);

    /**
     * 通过工位、负责人获取设备
     *
     * @param fid
     * @param username
     * @return
     */
    List<DeviceEntity> getListByFidAndUsername(Integer fid, String username, List<FacilitiesEntity> facList, List<FacUserEntity> users);

    /**
     * 获取用户负责的工位列表
     *
     * @param username
     * @return
     */
    List<Integer> getFacListByUsername(String username);

    /**
     * 获取员工绑定的工位
     *
     * @param username
     * @return
     */
    List<Integer> getFidByUsername(String username);

    /**
     * 获取对应model_code的设备列表
     *
     * @param code
     * @return
     */
    List<DeviceEntity> getDeviceByModelCode(String code);

    /**
     * 查询工位下计数设备及计数指标
     *
     * @param fid
     * @return
     */
    FacSensorEntity getCountDeviceAndTarget(Integer fid, String type);

    /**
     * 工位 -> 生产设备 -> 计数器
     *
     * @param fid
     * @param sensorType
     * @return
     */
    String getDeviceWithCounter(@Param("fid") Integer fid, @Param("sensorType") Integer sensorType);

    Page<DeviceEntity> getList(String sql, Page<Object> page);
}
