package com.yelink.dfs.service.sensor;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.sensor.SensorProductEntity;
import com.yelink.dfs.entity.sensor.dto.IotProductDTO;

import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-09-23 16:35
 */
public interface SensorProductService extends IService<SensorProductEntity> {

    /**
     * 根据sensorType查询IOT可绑定的productKey列表
     *
     * @return
     */
    List<IotProductDTO> getIotProductKeys(String sensorType);
}
