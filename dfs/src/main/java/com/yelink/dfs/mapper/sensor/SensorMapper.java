package com.yelink.dfs.mapper.sensor;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.sensor.SensorEntity;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * SensorMapper
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:16
 */
@Repository
public interface SensorMapper extends BaseMapper<SensorEntity> {

    /**
     * 根据设备eui更新设备心跳周期
     *
     * @param eui
     * @param heartPeriod
     */
    void updateHeartPeriodByEui(String eui, String heartPeriod);

    /**
     * 通过设施id查询出关联的传感器
     *
     * @param fid
     * @return
     */
    List<SensorEntity> getSensorListByFid(Integer fid);

    /**
     * 通过设施id查询出关联的传感器
     *
     * @param page
     * @param fid
     * @return
     */
    Page<SensorEntity> getSensorPageByFid(Page page, Integer fid);

    /**
     * 设备监控大屏
     *
     * @param page
     * @param cubicleCode
     * @param produceCode
     * @param code
     * @return
     */
    Page<SensorEntity> screenList(Page page, int cubicleCode, int produceCode, int[] code);

    /**
     * 安全生产监控大屏
     *
     * @return
     */
    Page<SensorEntity> safetyList(Page page, int securityCode, int[] code);

    /**
     * 查询采集设备列表
     *
     * @param page
     * @param eui
     * @param name
     * @param sensorType
     * @return
     */
    Page<SensorEntity> sensorList(Page page, String eui, String name, String sensorType);

    /**
     * 增加分区
     */
    void addPartition();

    /**
     * 查询所有符合条件的采集设备（不分页）
     *
     * @param eui 设备编码
     * @param name 设备名称
     * @param sensorType 设备类型
     * @return 设备列表
     */
    List<SensorEntity> sensorListAll(@Param("eui") String eui, @Param("name") String name, @Param("sensorType") String sensorType);
}
