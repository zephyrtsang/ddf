package com.yelink.inner.service.impl.kafka.junlan;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.device.dto.junlan.AoiMachineDO;
import com.yelink.dfs.entity.iot.WorkOrderBarcodeEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.iot.WorkOrderBarcodeService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.data.access.SensorValueTemplate;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.SensorDataByKafkaService;
import com.yelink.inner.service.impl.kafka.KafkaCommonMethod;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

/**
 * @author zhaung
 * AOI设备数据处理（采集条码）
 * @Date 2022/1/21 09:59
 */
@Slf4j
@AllArgsConstructor
@Service("aoiMachine")
@ConditionalOnProperty(value = "factory", havingValue = "junlan", matchIfMissing = true)
public class AoiMachineServiceImpl implements SensorDataByKafkaService {
    private SensorHandler sensorHandler;
    private KafkaCommonMethod kafkaCommonMethod;
    private WorkOrderBarcodeService barcodeService;
    private CommonService commonService;
    private WorkOrderService workOrderService;
    private RecordWorkOrderDayCountService recordWorkOrderDayCountService;

    private static final String ENAME = "barcode";
    private static final String NAME = "工单成品码";

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        // 获取设备指标list列表
        JSONArray jsonArray = params.getJSONArray(Constant.LIST);
        if (jsonArray == null) {
            return;
        }
        List<AoiMachineDO> aoiMachineDOS = jsonArray.toJavaList(AoiMachineDO.class);
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        HashSet<String> workOrderSet = new HashSet<>();
        // 只要扫到一个条码，更新同一个条码集的所有条码
        for (AoiMachineDO aoiMachineDO : aoiMachineDOS) {
            // 条码为空，跳过
            if (StringUtils.isEmpty(aoiMachineDO.getBarcode())) {
                continue;
            }
            // 获取工单编号（采集的条码信息若是24/25位，则根据倒数第14位（含）开始往前截取工单编号）
            if (aoiMachineDO.getBarcode().length() != 24 && aoiMachineDO.getBarcode().length() != 25) {
                continue;
            }
            LambdaUpdateWrapper<WorkOrderBarcodeEntity> barcodeWrapper = new LambdaUpdateWrapper<>();
            barcodeWrapper.eq(WorkOrderBarcodeEntity::getBarcode, aoiMachineDO.getBarcode());
            WorkOrderBarcodeEntity barcodeEntity = barcodeService.getOne(barcodeWrapper);
            // 避免重复读取数据
            if (barcodeEntity == null || barcodeEntity.getProduceFid() != null) {
                continue;
            }
            String workOrderNum = aoiMachineDO.getBarcode().substring(0, aoiMachineDO.getBarcode().length() - 13);
            // 获取工位
            Integer fid = commonService.getFidWhichBindSensor(jsonDataEntity, workOrderNum);
            LambdaUpdateWrapper<WorkOrderBarcodeEntity> barcodeUpdate = new LambdaUpdateWrapper<>();
            barcodeUpdate.eq(WorkOrderBarcodeEntity::getBarcodeSet, barcodeEntity.getBarcodeSet())
                    .set(WorkOrderBarcodeEntity::getProduceFid, fid)
                    .set(WorkOrderBarcodeEntity::getProduceTime, aoiMachineDO.getInspectTime());
            barcodeService.update(barcodeUpdate);
            // 查询相同条码集的条码
            LambdaUpdateWrapper<WorkOrderBarcodeEntity> barcodeSetWrapper = new LambdaUpdateWrapper<>();
            barcodeSetWrapper.eq(WorkOrderBarcodeEntity::getBarcodeSet, barcodeEntity.getBarcodeSet());
            List<WorkOrderBarcodeEntity> barcodeSetList = barcodeService.list(barcodeSetWrapper);
            for (WorkOrderBarcodeEntity entity : barcodeSetList) {
                sensorValueList.add(SensorValueTemplate.builder()
                        .ename(ENAME).name(NAME).value(entity.getBarcode()).build());
            }
            workOrderSet.add(workOrderNum);
        }
        // 推送sensor数据
        for (SensorValueTemplate valueTemplate : sensorValueList) {
            List<SensorValueTemplate> list = new ArrayList<>();
            list.add(valueTemplate);
            pushSensorData(jsonDataEntity, list);
        }

        for (String workOrder : workOrderSet) {
            WorkOrderEntity workOrderEntity = workOrderService.getWorkOrderByNumber(workOrder);

            LambdaUpdateWrapper<WorkOrderBarcodeEntity> barcodeWrapper = new LambdaUpdateWrapper<>();
            barcodeWrapper.eq(WorkOrderBarcodeEntity::getWorkOrderNum, workOrderEntity.getWorkOrderNumber())
                    .isNotNull(WorkOrderBarcodeEntity::getProduceTime);
            Long count = barcodeService.count(barcodeWrapper);

            //处理工单产量
            //更新自动报工记录成功，更新工单
            WorkOrderEntity build = WorkOrderEntity.builder()
                    .workOrderId(workOrderEntity.getWorkOrderId())
                    .finishCount(count.doubleValue()).build();
            build.setProgress(build.getFinishCount() / getQuantity(workOrderEntity));
            workOrderService.updateById(build);

            //更新工单每日完成量
            workOrderEntity.setFinishCount(build.getFinishCount());
            recordWorkOrderDayCountService.updateWorkOrderDayCountOnly(workOrderEntity);
        }
    }

    private Double getQuantity(WorkOrderEntity workOrderEntity) {
        Double packageQuantity = workOrderEntity.getPackageQuantity();
        Double planQuantity = workOrderEntity.getPlanQuantity();
        return packageQuantity != null ? packageQuantity : planQuantity;
    }

    /**
     * 推送sensor数据
     */
    private void pushSensorData(JsonObjectEntity jsonDataEntity, List<SensorValueTemplate> sensorValueList) {
        // 获取sensorValue值
        String sensorValue = JSONObject.toJSONString(sensorValueList);
        SensorEntity aoiMachineEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.AOI_MACHINE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.AOI_MACHINE.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(aoiMachineEntity);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        // 更新设备型号及存储到redis数据库
        sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
        kafkaCommonMethod.occurAlarm(jsonDataEntity);
    }


}
