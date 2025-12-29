package com.yelink.dfs.mapper.model;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.model.FacSensorEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import org.springframework.stereotype.Repository;

import java.util.List;


/**
 * FacSensorMapper
 *
 * @author zengzhengfu
 * @Date 2020-12-18 10:41
 */
@Repository
public interface FacSensorMapper extends BaseMapper<FacSensorEntity> {

    /**
     * 获取最后一个计数器
     *
     * @param fid
     * @param sensorType
     * @return
     */
    FacSensorEntity getCounterEui(Integer fid, Integer sensorType);

    /**
     * 查找该传感器绑定的主要设备
     *
     * @param eui
     * @return
     */
    Integer getOneFidByEui(String eui);

    /**
     * 通过看板eui查询所绑定的产线id
     *
     * @param eui
     * @return
     */
    Integer getProductionLineByBoardEui(String eui);

    /**
     * 获取报工工位
     *
     * @param eui
     * @param reportCode
     * @return
     */
    List<FacilitiesEntity> getReportFacsByEui(String eui, List<Integer> reportCode);
}
