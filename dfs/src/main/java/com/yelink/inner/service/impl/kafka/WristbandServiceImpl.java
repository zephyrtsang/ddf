package com.yelink.inner.service.impl.kafka;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.inner.config.ProfileLeading;
import com.yelink.inner.constant.IotDataHandleModelConstant;
import com.yelink.inner.constant.ProductInfoConstant;
import com.yelink.inner.constant.SensorBrandFirm;
import com.yelink.inner.constant.SensorPowerType;
import com.yelink.inner.constant.SensorTransmissionMode;
import com.yelink.inner.constant.WristbandDeviceIOnOffStateEnum;
import com.yelink.inner.constant.WristbandMachineStateEnum;
import com.yelink.inner.constant.WristbandStateEnum;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.data.access.SensorValueTemplate;
import com.yelink.inner.data.access.WristBandValue;
import com.yelink.inner.data.access.WristbandData;
import com.yelink.inner.data.access.WristbandProperties;
import com.yelink.inner.data.push.WristbandConfig;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.SensorBatchDataByKafkaService;
import com.yelink.inner.service.SensorTargetService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


/**
 * @Description: 机器手环
 * @Author: zhengfu
 * @Date: 2020/10/18
 */
@Slf4j
@AllArgsConstructor
@Service("wristband")
public class WristbandServiceImpl implements SensorBatchDataByKafkaService {

    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private ProfileLeading profileLeading;
    @Autowired
    private SensorTargetService sensorTargetService;
    @Autowired
    private WorkPropertise workPropertise;

    @Override
    public void converterData(List<JsonObjectEntity> jsonDataEntities) {

        List<SensorEntity> sensorEntities = new ArrayList<>();

        for (JsonObjectEntity jsonDataEntity : jsonDataEntities) {
            JSONObject params = jsonDataEntity.getParams();
            WristbandProperties wristbandProperties = params.toJavaObject(WristbandProperties.class);

            //传感器数据
            WristbandData sensorData = WristbandData.builder().properties(wristbandProperties).build();

            //传感器数据
            SensorEntity entity = SensorEntity.builder()
                    .modelName(IotDataHandleModelConstant.MODEL_NAME_DC_INNER)
                    .eui(jsonDataEntity.getDevName())
                    .supportSetDown(false)
                    .sensorType(SensorTypeCodeEnum.WRISTBAND.getCode())
                    .sensorTypeName(SensorTypeCodeEnum.WRISTBAND.getName())
                    .power(100)
                    .powerType(SensorPowerType.DIRECT)
                    .powerVoltage(String.valueOf(200.0f))
                    .transMode(SensorTransmissionMode.FOUR_G)
                    .productId(ProductInfoConstant.YELINK_WRISTBAND)
                    .eventTime(jsonDataEntity.getDate())
                    .deviceId(jsonDataEntity.getTopic())
                    .brand(SensorBrandFirm.BRAND)
                    .firm(SensorBrandFirm.BRAND)
                    .spModel(ProductInfoConstant.YELINK_WRISTBAND)
                    .objectState(workPropertise.getSensorRunning())
                    .initSensorValue(JSON.toJSONString(jsonDataEntity))
                    .build();
            WristBandValue wristBandValue = getSensorValue(sensorData.getProperties());

            //设备不存在，第一次入网，则设置config
            SensorEntity sensorByEui = sensorHandler.getSensorByEui(entity.getEui());

            if (sensorByEui == null || StringUtils.isBlank(sensorByEui.getAlarmConfig())) {
                // json文件读取需要设置的阈值
                List<JSONObject> config = profileLeading.getProfileObjByProductId(ProductInfoConstant.YELINK_WRISTBAND);
                entity.setAlarmConfig(JSON.toJSONString(config, SerializerFeature.WriteMapNullValue));
                sensorHandler.pushAccessNetMessage(entity);
            } else {
                entity.setAlarmConfig(sensorByEui.getAlarmConfig());
            }

            //判断是否超出阈值
            String alarmConfig = entity.getAlarmConfig();
            List<JSONObject> config = JSON.parseArray(alarmConfig, JSONObject.class);
            if (config != null) {
                isNormal(sensorData, entity, wristBandValue, config);
            }
            //调用方法处理工位状态
            sensorTargetService.parseWristBandTarget(entity);
            sensorEntities.add(entity);
        }

        sensorHandler.accessOrMeasureBatch(sensorEntities);
    }

    private WristBandValue getSensorValue(WristbandProperties properties) {

        WristBandValue build = WristBandValue.builder()
                .UA(new SensorValueTemplate(SensorParamEnum.WRISTBAND_UA, String.valueOf(properties.getUA())))
                .UB(new SensorValueTemplate(SensorParamEnum.WRISTBAND_UB, String.valueOf(properties.getUB())))
                .UC(new SensorValueTemplate(SensorParamEnum.WRISTBAND_UC, String.valueOf(properties.getUC())))
                .IA(new SensorValueTemplate(SensorParamEnum.WRISTBAND_IA, String.valueOf(properties.getIA())))
                .IB(new SensorValueTemplate(SensorParamEnum.WRISTBAND_IB, String.valueOf(properties.getIB())))
                .IC(new SensorValueTemplate(SensorParamEnum.WRISTBAND_IC, String.valueOf(properties.getIC())))
                .PT(new SensorValueTemplate(SensorParamEnum.WRISTBAND_PT, String.valueOf(properties.getPT())))
                .QT(new SensorValueTemplate(SensorParamEnum.WRISTBAND_QT, String.valueOf(properties.getQT())))
                .EPT(new SensorValueTemplate(SensorParamEnum.WRISTBAND_EPT, String.valueOf(properties.getEPT())))
//                .Uab(new SensorValueTemplate(SensorParamEnum.WRISTBAND_UAB, String.valueOf(properties.getUab())))
//                .Ubc(new SensorValueTemplate(SensorParamEnum.WRISTBAND_UBC, String.valueOf(properties.getUbc())))
//                .Uac(new SensorValueTemplate(SensorParamEnum.WRISTBAND_UAC, String.valueOf(properties.getUac())))
//                .COS(new SensorValueTemplate(SensorParamEnum.WRISTBAND_COS, String.valueOf(properties.getCOS())))
//                .Ep(new SensorValueTemplate(SensorParamEnum.WRISTBAND_EP, String.valueOf(properties.getEp())))
//                .VPer(new SensorValueTemplate(SensorParamEnum.WRISTBAND_VPER, String.valueOf(properties.getVPer())))
//                .LPer(new SensorValueTemplate(SensorParamEnum.WRISTBAND_LPER, String.valueOf(properties.getLPer())))
//                .CHAT(new SensorValueTemplate(SensorParamEnum.WRISTBAND_CHAT, String.valueOf(properties.getCHAT())))
//                .CHBT(new SensorValueTemplate(SensorParamEnum.WRISTBAND_CHBT, String.valueOf(properties.getCHBT())))
//                .CHCT(new SensorValueTemplate(SensorParamEnum.WRISTBAND_CHCT, String.valueOf(properties.getCHCT())))
//                .VHAT(new SensorValueTemplate(SensorParamEnum.WRISTBAND_VHAT, String.valueOf(properties.getVHAT())))
//                .VHBT(new SensorValueTemplate(SensorParamEnum.WRISTBAND_VHBT, String.valueOf(properties.getVHBT())))
//                .VHCT(new SensorValueTemplate(SensorParamEnum.WRISTBAND_VHCT, String.valueOf(properties.getVHCT())))
//                .Enow(new SensorValueTemplate(SensorParamEnum.WRISTBAND_ENOW, String.valueOf(properties.getEnow())))
//                .DMD(new SensorValueTemplate(SensorParamEnum.WRISTBAND_DMD, String.valueOf(properties.getDMD())))
//                .DMDT(new SensorValueTemplate(SensorParamEnum.WRISTBAND_DMDT, String.valueOf(properties.getDMDT())))
//                .Eq(new SensorValueTemplate(SensorParamEnum.WRISTBAND_EQ, String.valueOf(properties.getEq())))
//                .En(new SensorValueTemplate(SensorParamEnum.WRISTBAND_EN, String.valueOf(properties.getEn())))
//                .Pta(new SensorValueTemplate(SensorParamEnum.WRISTBAND_PTA, String.valueOf(properties.getPta())))
//                .Ptb(new SensorValueTemplate(SensorParamEnum.WRISTBAND_PTB, String.valueOf(properties.getPtb())))
//                .Ptc(new SensorValueTemplate(SensorParamEnum.WRISTBAND_PTC, String.valueOf(properties.getPtc())))
//                .Status(new SensorValueTemplate(SensorParamEnum.WRISTBAND_STATUS, WristbandStateEnum.getByStateCode(properties.getStatus()).getStateDesc()))
//                .switchingMachineInformation(new SensorValueTemplate(SensorParamEnum.SWITCHING_MACHINE_INFORMATION, WristbandStateEnum.getByStateCode(properties.getSwitchingMachineInformation()).getStateDesc()))
//                .machineSwitchingInformation(new SensorValueTemplate(SensorParamEnum.MACHINE_SWITCHING_INFORMATION, WristbandMachineStateEnum.getByStateCode(properties.getMachineSwitchingInformation()).getStateDesc()))
//                .equipmentCurrentBrokenState(new SensorValueTemplate(SensorParamEnum.EQUIPMENT_CURRENT_BROKEN_STATE, WristbandDeviceIOnOffStateEnum.getByStateCode(properties.getEquipmentCurrentBrokenState()).getStateDesc()))
                .build();
        WristbandStateEnum stateEnum = WristbandStateEnum.getByStateCode(properties.getSwitchingMachineInformation());
        WristbandMachineStateEnum machineStateEnum = WristbandMachineStateEnum.getByStateCode(properties.getMachineSwitchingInformation());
        WristbandDeviceIOnOffStateEnum deviceIOnOffStateEnum = WristbandDeviceIOnOffStateEnum.getByStateCode(properties.getEquipmentCurrentBrokenState());
        if (stateEnum != null) {
            build.setSwitchingMachineInformation(new SensorValueTemplate(SensorParamEnum.SWITCHING_MACHINE_INFORMATION, stateEnum.getStateDesc()));
        }
        if (machineStateEnum != null) {
            build.setMachineSwitchingInformation(new SensorValueTemplate(SensorParamEnum.MACHINE_SWITCHING_INFORMATION, machineStateEnum.getStateDesc()));
        }
        if (deviceIOnOffStateEnum != null) {
            build.setEquipmentCurrentBrokenState(new SensorValueTemplate(SensorParamEnum.EQUIPMENT_CURRENT_BROKEN_STATE, deviceIOnOffStateEnum.getStateDesc()));
        }
        return build;
    }

    private void isNormal(WristbandData sensorData, SensorEntity entity, WristBandValue wristBandValue, List<JSONObject> config) {
        JSONObject configJson = sensorHandler.getProfileConfig(config);
        WristbandProperties properties = sensorData.getProperties();

        boolean iaNormal = true;
        boolean ibNormal = true;
        boolean icNormal = true;
        if (properties.getIA() < configJson.getFloat(WristbandConfig.IA_LOWER_LIMIT) || properties.getIA() > configJson.getFloat(WristbandConfig.IA_UPPER_LIMIT)) {
            iaNormal = false;
        }
        if (properties.getIB() < configJson.getFloat(WristbandConfig.IB_LOWER_LIMIT) || properties.getIB() > configJson.getFloat(WristbandConfig.IB_UPPER_LIMIT)) {
            ibNormal = false;
        }
        if (properties.getIC() < configJson.getFloat(WristbandConfig.IC_LOWER_LIMIT) || properties.getIC() > configJson.getFloat(WristbandConfig.IC_UPPER_LIMIT)) {
            icNormal = false;
        }

        if (properties.getIA() == 0 && properties.getIB() == 0 && properties.getIC() == 0) {
            entity.setObjectState(workPropertise.getSensorStop());
        } else if (!iaNormal && !ibNormal && !icNormal) {
            //所有都不在范围内
            entity.setObjectState(workPropertise.getSensorPause());
        } else {
            entity.setObjectState(workPropertise.getSensorRunning());
        }

        String sensorValueStr = JSON.toJSONString(wristBandValue);
        //转换格式
        JSONObject sensorValueJsonObject = JSONObject.parseObject(sensorValueStr);
        Collection<Object> values = sensorValueJsonObject.values();
        entity.setSensorValue(JSON.toJSONString(values));
    }


    @Override
    public void converterAlarm(List<JsonObjectEntity> jsonDataEntities) {

    }


}


