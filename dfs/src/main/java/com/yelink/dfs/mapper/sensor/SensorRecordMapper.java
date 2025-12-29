package com.yelink.dfs.mapper.sensor;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.sensor.SensorRecordEntity;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * SensorRecordMapper
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:16
 */
@Repository
public interface SensorRecordMapper extends BaseMapper<SensorRecordEntity> {
    /**
     * 新增采集器记录
     *
     * @param sensorEntity
     * @param currentDate
     */
    void add(@Param("sensorEntity") SensorEntity sensorEntity, Date currentDate);

    /**
     * 批量新增采集器记录
     *
     * @param sensorEntities
     * @param currentDate
     */
    void addBatch(@Param("sensorEntities") List<SensorEntity> sensorEntities, Date currentDate);

    /**
     * 查询指定设备指定数据量的最新心跳时间
     *
     * @param alarmCode
     * @param eui
     * @param limit
     * @return
     */
    List<Date> limitByEuiCode(String alarmCode, String eui, int limit);


    /**
     * 批量保存SensorRecordEntity
     *
     * @param sensorRecordEntities
     */
    void saveBatch(List<SensorRecordEntity> sensorRecordEntities);

    /**
     * 查询时间和采集记录值列表
     *
     * @param eui
     * @param startDate
     * @param endDate
     * @return
     */
    List<SensorRecordEntity> getCreateTimeAndSensorValueList(String eui, String startDate, String endDate);

    /**
     * 查询最大id
     *
     * @return
     */
    Long selectMaxId();

}
