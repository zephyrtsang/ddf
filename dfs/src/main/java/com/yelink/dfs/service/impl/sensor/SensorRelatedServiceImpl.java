package com.yelink.dfs.service.impl.sensor;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.sensor.SensorRelatedEntity;
import com.yelink.dfs.mapper.sensor.SensorRelatedMapper;
import com.yelink.dfs.service.sensor.SensorRelatedService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2022-03-04 22:36
 */
@Service
@AllArgsConstructor
public class SensorRelatedServiceImpl extends ServiceImpl<SensorRelatedMapper, SensorRelatedEntity> implements SensorRelatedService {

    /**
     * 获取绑定的采集器
     *
     * @param sensorId
     * @return
     */
    @Override
    public SensorRelatedEntity getRelatedSensors(Integer sensorId) {
        LambdaQueryWrapper<SensorRelatedEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SensorRelatedEntity::getSensorId, sensorId)
                .last("limit 1");
        return this.getOne(wrapper);
    }

}
