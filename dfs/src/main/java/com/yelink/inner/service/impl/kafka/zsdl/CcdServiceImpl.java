package com.yelink.inner.service.impl.kafka.zsdl;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.code.CodeReportAttributeEnum;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.service.code.CodeTargetRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.target.TargetDictService;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeTargetRecordEntity;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.SensorDataByKafkaService;
import com.yelink.inner.service.impl.kafka.KafkaCommonMethod;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 电炉设备
 *
 * @author xiong
 * @Date 2021/8/4 10:27
 */
@Slf4j
@AllArgsConstructor
@Service("CcdDetection")
@ConditionalOnProperty(value = "factory", havingValue = "zsdl", matchIfMissing = true)
public class CcdServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;
    @Autowired
    private DeviceSensorService deviceSensorService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private ProductFlowCodeService productFlowCodeService;
    @Autowired
    private FacilitiesService facilitiesService;
    @Autowired
    private ProductionLineService productionLineService;
    @Autowired
    private TargetDictService targetDictService;
    @Autowired
    private ProductFlowCodeRecordService productFlowCodeRecordService;
    @Autowired
    private CodeTargetRecordService codeTargetRecordService;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        //处理参数
        String sensorValue = kafkaCommonMethod.getSensorValueByTargetModel(jsonDataEntity);
        // 构造SensorEntity对象
        SensorEntity sensorEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.COMMON_COLLECTOR.getCode())
                .sensorTypeName(SensorTypeCodeEnum.COMMON_COLLECTOR.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送到数据库的sensor表
        sensorHandler.accessOrMeasure(sensorEntity);
        // 推送到redis队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        dealData(jsonDataEntity);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
        //新的告警处理方法，适用于一个采集器对应多个设备的情况
        kafkaCommonMethod.occurAlarm(jsonDataEntity);
    }

    private void dealData(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        String codeNumber = null;
        Boolean isDefect = false;
        Double detectionResultValue = null, detectionTarget = null, detectionUp = null, detectionDown = null;
        List<CodeTargetRecordEntity> codeTargetRecordEntityList = new ArrayList<>();
        for (Map.Entry<String, Object> stringObjectEntry : params.entrySet()) {
            if (SensorParamEnum.QR_CODE.getEname().equals(stringObjectEntry.getKey())) {
                codeNumber = stringObjectEntry.getValue().toString();

            } else if (SensorParamEnum.DETECTION_RESULT.getEname().equals(stringObjectEntry.getKey())) {
                String detectionResult = stringObjectEntry.getValue().toString();
                if ("0".equals(detectionResult)) {
                    isDefect = true;
                }
            } else if (SensorParamEnum.DETECTION_RESULT_VALUE.getEname().equals(stringObjectEntry.getKey())) {
                detectionResultValue = Double.valueOf(stringObjectEntry.getValue().toString());
            } else if (SensorParamEnum.DETECTION_TARGET.getEname().equals(stringObjectEntry.getKey())) {
                detectionTarget = Double.valueOf(stringObjectEntry.getValue().toString());
            } else if (SensorParamEnum.DETECTION_UP.getEname().equals(stringObjectEntry.getKey())) {
                detectionUp = Double.valueOf(stringObjectEntry.getValue().toString());
            } else if (SensorParamEnum.DETECTION_DOWN.getEname().equals(stringObjectEntry.getKey())) {
                detectionDown = Double.valueOf(stringObjectEntry.getValue().toString());
            }
            TargetDictEntity targetDictEntity = targetDictService.getByTargetName(stringObjectEntry.getKey());
            CodeTargetRecordEntity codeTargetRecordEntity = CodeTargetRecordEntity.builder()
                    .targetEname(stringObjectEntry.getKey()).targetName(targetDictEntity == null ? null : targetDictEntity.getTargetCnname())
                    .unit(targetDictEntity == null ? null : targetDictEntity.getUnit()).value(stringObjectEntry.getValue().toString()).build();
            codeTargetRecordEntityList.add(codeTargetRecordEntity);
        }
        if (detectionResultValue != null && detectionTarget != null && detectionUp != null && detectionDown != null) {
            Double up = detectionTarget + detectionUp;
            Double down = detectionTarget - detectionDown;
            if (detectionResultValue < down || detectionResultValue > up) {
                isDefect = true;
            }
        }
        List<DeviceSensorEntity> deviceSensorEntityList = deviceSensorService.getDeviceSensorEntity(jsonDataEntity.getDevName());
        if (CollectionUtils.isEmpty(deviceSensorEntityList)) {
            return;
        }
        //添加流水码记录
        ProductFlowCodeEntity productFlowCodeEntity = productFlowCodeService.analysisCode(codeNumber, ProductFlowCodeTypeEnum.PRODUCT_FLOW_CODE.getCode(), null);
        //拿到工位列表
        Map<Integer, FacilitiesEntity> fids = new HashMap(1);
        for (DeviceSensorEntity deviceSensorEntity : deviceSensorEntityList) {
            DeviceEntity deviceEntity = deviceService.getById(deviceSensorEntity.getDeviceId());
            FacilitiesEntity facilitiesEntity = facilitiesService.getById(deviceEntity.getFid());
            fids.put(facilitiesEntity.getFid(), facilitiesEntity);
        }
        for (Integer fid : fids.keySet()) {
            FacilitiesEntity facilitiesEntity = fids.get(fid);
            String lineName = productionLineService.getById(facilitiesEntity.getProductionLineId()).getName();
            //添加扫码记录
            ProductFlowCodeRecordEntity productFlowCodeRecordEntity = ProductFlowCodeRecordEntity.builder()
                    .productFlowCode(productFlowCodeEntity.getProductFlowCode())
                    .relationNumber(productFlowCodeEntity.getRelationNumber())
                    .type(productFlowCodeEntity.getType())
                    .lineId(facilitiesEntity.getProductionLineId())
                    .lineName(lineName)
                    .FacId(facilitiesEntity.getFid())
                    .FacName(facilitiesEntity.getFname())
//                        .produreId()
//                        .produreName()
                    .materialName(productFlowCodeEntity.getMaterialName())
                    .materialCode(productFlowCodeEntity.getMaterialCode())
                    .reportTime(jsonDataEntity.getDate())
                    .deviceId(null)
                    .reportAttribute(CodeReportAttributeEnum.AUTO_REPORT.getCode())
                    .isReport(true)
                    .isInput(true)
                    .build();
            productFlowCodeRecordService.save(productFlowCodeRecordEntity);

            //添加关联指标
            if (!CollectionUtils.isEmpty(codeTargetRecordEntityList)) {
                for (CodeTargetRecordEntity codeTargetRecordEntity : codeTargetRecordEntityList) {
                    codeTargetRecordEntity.setCodeRecordId(productFlowCodeRecordEntity.getId());
                }
                codeTargetRecordService.saveBatch(codeTargetRecordEntityList);
            }
        }
        //添加不合格质检记录
        if (isDefect) {
            for (Integer fid : fids.keySet()) {
                kafkaCommonMethod.addUnqualifiedRecord(fid, codeNumber, 1);
            }
        }
    }

}
