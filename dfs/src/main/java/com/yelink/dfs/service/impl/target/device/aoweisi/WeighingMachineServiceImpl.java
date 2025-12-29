package com.yelink.dfs.service.impl.target.device.aoweisi;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.model.ModelIdEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.constant.target.TargetParamEnum;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.management.PackageRecordEntity;
import com.yelink.dfs.entity.management.dto.PackagingPropertiesDTO;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.device.DeviceSensorMapper;
import com.yelink.dfs.service.barcode.BarCodeService;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.common.RedisService;
import com.yelink.dfs.service.management.PackageRecordService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfscommon.constant.dfs.barcode.BarCodeTypeEnum;
import com.yelink.inner.data.access.SensorValueTemplate;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author xiong
 * @Date 2021/11/19 15:39
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.WEIGHING_MACHINE_AUTO_COLLECT)
@ConditionalOnProperty(value = "factory", havingValue = "aws", matchIfMissing = true)
public class WeighingMachineServiceImpl implements MethodService {
    private DeviceMapper deviceMapper;
    private DeviceSensorMapper deviceSensorMapper;
    private CommonService commonService;
    private ModelService modelService;
    private RedisTemplate redisTemplate;
    private RedisService redisService;
    private PackageRecordService packageRecordService;
    private BarCodeService barCodeService;
    private MaterialService materialService;

    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        log.debug("weighingMachineAutoCollect开始");
        //拿到对应模块下的所有设备
        QueryWrapper<DeviceEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
        List<DeviceEntity> list = deviceMapper.selectList(qw);
        for (DeviceEntity entity : list) {
            dealDeviceCurrent(entity);
        }
    }

    /**
     * 将设备记录数据插入各个指标记录表
     *
     * @param entity
     */
    private void dealDeviceCurrent(DeviceEntity entity) {
        // 查到设备关联的采集设备
        List<SensorEntity> sensorEntities = deviceSensorMapper.getSensorByDeviceId(entity.getDeviceId());
        for (SensorEntity sensorEntity : sensorEntities) {
            if (sensorEntity != null && sensorEntity.getSensorType().equals(SensorTypeCodeEnum.COMMON_COLLECTOR.getCode())) {
                String key = RedisKeyPrefix.DEVICE_SENSOR_VALUE + sensorEntity.getEui() + "_" + entity.getDeviceId();
                if (Boolean.FALSE.equals(redisTemplate.hasKey(key))) {
                    return;
                }
                // 从Redis中获取采集数据
                String sensorValue = redisService.popData(key);
                if (StringUtils.isBlank(sensorValue)) {
                    return;
                }
                List<SensorValueTemplate> sensorValueTemplates = JSON.parseArray(sensorValue, SensorValueTemplate.class);
                //处理称重机设备上报的数据
                ModelEntity modelEntity = modelService.getById(entity.getModelId());
                if (modelEntity.getCode().equals(ModelIdEnum.WEIGHING_MACHINE.getCode())) {
                    String workOrderNumber = null;
                    String materialCode = null;
                    String materialName = null;
                    String packageProperties= null;
                    String barCode = sensorValueTemplates.stream()
                            .filter(o -> o.getEname().equals(TargetParamEnum.QR_CODE.getEname()))
                            .collect(Collectors.toList())
                            .get(0).getValue();
                    //查询是否有匹配的批次号 没有则直接退出
                    BarCodeEntity barCodeEntity = barCodeService.getBarCodeByCode(barCode);
                    if (barCodeEntity == null) {
                        log.info("该{}条码信息查询不对相对应的批次信息！", barCode);
                        return;
                    }
                    //有批次号对应的数据则讲数据存入到包装记录表中
                    for (SensorValueTemplate sensorValueTemplate : sensorValueTemplates) {
                        List<PackagingPropertiesDTO> dtoArrayList = new ArrayList<>();
                        //条形码信息（条形码为系统的批次号,且该条码绑定的单据信息一定是工单信息）
                        if (sensorValueTemplate.getEname().equals(TargetParamEnum.QR_CODE.getEname())) {
                            //查询到的单据必须是工单绑定的成品条码
                            if (barCodeEntity.getRuleType().equals(BarCodeTypeEnum.FINISHED.getCode())) {
                                workOrderNumber = barCodeEntity.getRelateNumber();
                                materialCode = barCodeEntity.getMaterialCode();
                                materialName = materialService.lambdaQuery().select(MaterialEntity::getName)
                                        .eq(MaterialEntity::getCode,barCodeEntity.getMaterialCode()).one().getName();
                            }
                        } else {
                            //其他信息(包装属性信息)
                            dtoArrayList.add(PackagingPropertiesDTO.builder()
                                    .ename(sensorValueTemplate.getEname())
                                    .name(sensorValueTemplate.getName())
                                    .value(sensorValueTemplate.getValue()).build());
                        }
                        packageProperties = JSONArray.parseArray(JSON.toJSONString(dtoArrayList)).toString();
                    }
                    packageRecordService.save(PackageRecordEntity.builder()
                            .barCode(barCode)
                            .deviceId(entity.getDeviceId())
                            .workOrderNumber(workOrderNumber)
                            .materialCode(materialCode)
                            .materialName(materialName)
                            .packageAttribute(packageProperties)
                            .reportTime(new Date())
                            .build());
                    //处理指标（便于设备详情查看数据）
                    commonService.dealTarget(entity, key);
                    log.info("该{}条码插入成功！", barCode);
                }

            }
        }

    }
}
