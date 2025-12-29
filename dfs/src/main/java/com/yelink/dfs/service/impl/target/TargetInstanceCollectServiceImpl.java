package com.yelink.dfs.service.impl.target;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.TargetMethodEnum;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.BindEntity;
import com.yelink.dfs.entity.target.TargetInstanceCollectEntity;
import com.yelink.dfs.mapper.target.TargetInstanceCollectMapper;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacSensorService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.sensor.SensorService;
import com.yelink.dfs.service.target.TargetInstanceCollectService;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-08 10:06
 */
@Service
@AllArgsConstructor
public class TargetInstanceCollectServiceImpl extends ServiceImpl<TargetInstanceCollectMapper, TargetInstanceCollectEntity> implements TargetInstanceCollectService {

    private GridService gridService;
    private ProductionLineService lineService;
    private FacilitiesService facilitiesService;
    private SensorService sensorService;

    private FacSensorService facSensorService;
    private DeviceSensorService deviceSensorService;

    @Override
    public List<BindEntity> getAllCollector(String instanceType, Integer instanceId, String targetName) {

        List<BindEntity> bindEntities = new ArrayList<>();

        if (instanceType.equals(ModelEnum.AREA.getType())) {
            //厂区类型，查车间表，找出所有相关车间
            List<GridEntity> list = gridService.getAlllistByAid(instanceId);
            for (GridEntity gridEntity : list) {
                BindEntity bindEntity = BindEntity.builder()
                        .collectId(gridEntity.getGid())
                        .collectType(ModelEnum.GRID.getType())
                        .collectName(gridEntity.getGname())
                        .collectCode(gridEntity.getGcode())
                        .build();
                bindEntities.add(bindEntity);
            }
        } else if (instanceType.equals(ModelEnum.GRID.getType())) {
            //车间类型，查产线表，找出所有相关产线
            QueryWrapper<ProductionLineEntity> wrapper = new QueryWrapper<>();
            wrapper.lambda().eq(ProductionLineEntity::getGid, instanceId);
            List<ProductionLineEntity> list = lineService.list(wrapper);

            for (ProductionLineEntity lineEntity : list) {
                BindEntity bindEntity = BindEntity.builder()
                        .collectId(lineEntity.getProductionLineId())
                        .collectType(ModelEnum.LINE.getType())
                        .collectName(lineEntity.getName())
                        .collectCode(lineEntity.getProductionLineCode())
                        .build();
                bindEntities.add(bindEntity);
            }
        } else if (instanceType.equals(ModelEnum.LINE.getType())) {
            //产线类型，查工位表，找出所有相关工位
            QueryWrapper<FacilitiesEntity> wrapper = new QueryWrapper<>();
            wrapper.lambda().eq(FacilitiesEntity::getProductionLineId, instanceId);
            List<FacilitiesEntity> list = facilitiesService.list(wrapper);

            for (FacilitiesEntity facilitiesEntity : list) {
                BindEntity bindEntity = BindEntity.builder()
                        .collectId(facilitiesEntity.getFid())
                        .collectType(ModelEnum.FACILITY.getType())
                        .collectName(facilitiesEntity.getFname())
                        .collectCode(facilitiesEntity.getFcode())
                        .build();
                bindEntities.add(bindEntity);
            }

        } else if (instanceType.equals(ModelEnum.FACILITY.getType())) {
            //工位类型，查传感器关联表，找出所有相关传感器
            List<String> euis = facSensorService.getSensorEuis(instanceId);
            List<SensorEntity> sensorEntities = sensorService.getListByEuis(euis);
            //过滤掉计数器以外的传感器
            if (targetName.equals(TargetMethodEnum.FAC_DAY_COUNT.getTargetName())
                    || targetName.equals(TargetMethodEnum.FAC_COUNT_BY_ORDER.getTargetName())) {
                sensorEntities = sensorEntities.stream()
                        .filter(sensorEntity -> sensorEntity.getSensorType() == SensorTypeCodeEnum.COUNTER_SENSOR.getCode())
                        .collect(toList());
            }
            for (SensorEntity sensorEntity : sensorEntities) {
                BindEntity bindEntity = BindEntity.builder()
                        .collectId(sensorEntity.getId())
                        .collectName(sensorEntity.getName())
                        .collectCode(sensorEntity.getEui())
                        .collectType(ModelEnum.SENSOR.getType())
                        .build();
                bindEntities.add(bindEntity);
            }
        } else if (instanceType.equals(ModelEnum.DEVICE.getType())) {
            //设备类型，查设备传感器关联表，找出所有相关传感器
            List<String> euis = deviceSensorService.getEuisByDeviceId(instanceId);
            List<SensorEntity> sensorEntities = sensorService.getListByEuis(euis);
            for (SensorEntity sensorEntity : sensorEntities) {
                BindEntity bindEntity = BindEntity.builder()
                        .collectId(sensorEntity.getId())
                        .collectType(ModelEnum.SENSOR.getType())
                        .collectName(sensorEntity.getName())
                        .collectCode(sensorEntity.getEui())
                        .build();
                bindEntities.add(bindEntity);
            }
        } else {
            throw new ParamException(RespCodeEnum.TARGET_TYPE_NOT_FOUND.getMsgDes());
        }

        return bindEntities;
    }
}
