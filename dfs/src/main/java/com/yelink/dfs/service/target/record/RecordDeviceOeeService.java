package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.open.v1.device.dto.DeviceOeeChartDTO;
import com.yelink.dfs.open.v1.device.dto.DeviceOeeDTO;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author yejiarun
 * @Date 2021-06-03 20:08
 */
public interface RecordDeviceOeeService {

    /**
     * 获取设备oee列表
     * @param dto 入参
     * @return oee列表
     */
    Page<MetricsDeviceOeeEntity> oeeList(DeviceOeeChartDTO dto);

    /**
     * 获取OEE时间曲线
     * @param dto 入参
     * @return 时间曲线
     */
    Map<String, MetricsDeviceOeeEntity> getOeeChart(DeviceOeeChartDTO dto);



    /**
     * 获取设备某天的数据
     *
     * @param deviceId
     * @param now
     * @return
     */
    MetricsDeviceOeeEntity getOneByDate(Integer deviceId, Date now);

    /**
     * 通过设备编码查询oee、时间效率、性能效率
     *
     * @param dto
     * @return
     */
    List<MetricsDeviceOeeEntity> deviceOee(DeviceOeeDTO dto);

    /**
     * 批量获取设备某天的数据
     *
     * @param deviceIds
     * @param now
     * @return
     */
    List<MetricsDeviceOeeEntity> getListByDate(List<Integer> deviceIds, Date now, String selectColumns);
}
