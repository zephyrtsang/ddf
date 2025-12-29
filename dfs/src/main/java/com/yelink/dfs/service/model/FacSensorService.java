package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.FacSensorEntity;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-18 10:41
 */
public interface FacSensorService extends IService<FacSensorEntity> {
    /**
     * 批量绑定
     *
     * @param fid
     * @param list
     */
    void bind(Integer fid, List<FacSensorEntity> list);

    /**
     * 通过传感器eui查询绑定关系
     *
     * @param eui
     * @return
     */
    FacSensorEntity getOneFacSensorByEui(String eui);

    List<String> getSensorEuis(Integer facId);

    /**
     * 查询工位绑定的传感器
     *
     * @param fid
     * @return
     */
    List<FacSensorEntity> getSensorEuiList(Integer fid);

    /**
     * 通过传感器查询工位传感器关联表的数据
     * @param eui
     * @return
     */
    List<FacSensorEntity> getFacSensorListByEui(String eui);
}
