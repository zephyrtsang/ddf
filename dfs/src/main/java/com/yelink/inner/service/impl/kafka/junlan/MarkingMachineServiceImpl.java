package com.yelink.inner.service.impl.kafka.junlan;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.device.dto.junlan.MarkingMachineDO;
import com.yelink.dfs.entity.iot.WorkOrderBarcodeEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.iot.WorkOrderBarcodeService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import com.yelink.dfscommon.utils.DateUtil;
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
 * 打标机数据处理
 * @Date 2022/1/21 09:59
 */
@Slf4j
@AllArgsConstructor
@Service("markingMachine")
@ConditionalOnProperty(value = "factory", havingValue = "junlan", matchIfMissing = true)
public class MarkingMachineServiceImpl implements SensorDataByKafkaService {

    private SensorHandler sensorHandler;
    private KafkaCommonMethod kafkaCommonMethod;
    private WorkOrderBarcodeService barcodeService;
    private CommonService commonService;
    private WorkOrderService workOrderService;
    private ProductFlowCodeService productFlowCodeService;

    private static final String ENAME = "barcode";
    private static final String NAME = "工单成品码";
    private static final String ABNORMAL_ENAME = "abnormal_barcode";
    private static final String ABNORMAL_NAME = "异常码";

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        // 获取设备指标list列表
        JSONArray jsonArray = params.getJSONArray(Constant.LIST);
        if (jsonArray == null) {
            return;
        }
        List<MarkingMachineDO> markingMachineDOS = jsonArray.toJavaList(MarkingMachineDO.class);
        List<WorkOrderBarcodeEntity> barcodeList = new ArrayList<>();
        HashSet<String> workOrderSet = new HashSet<>();
        for (MarkingMachineDO markingMachineDO : markingMachineDOS) {
            List<SensorValueTemplate> sensorValueList = new ArrayList<>();
            // 条码为空，跳过
            if (StringUtils.isEmpty(markingMachineDO.getReadyBarcode())) {
                continue;
            }
            // 获取工单编号（采集的条码信息若是24/25位，则根据倒数第14位（含）开始往前截取工单编号）
            if (markingMachineDO.getReadyBarcode().length() != 24 && markingMachineDO.getReadyBarcode().length() != 25) {
                // 如果不是24/25位，也要存储到采集设备记录上去，便于排查问题
                pushData(jsonDataEntity, markingMachineDO, sensorValueList, ABNORMAL_ENAME, ABNORMAL_NAME);
                continue;
            }
            // 如果表里有重复的记录，则跳过
            LambdaQueryWrapper<WorkOrderBarcodeEntity> barcodeWrapper = new LambdaQueryWrapper<>();
            barcodeWrapper.eq(WorkOrderBarcodeEntity::getBarcode, markingMachineDO.getReadyBarcode());
            WorkOrderBarcodeEntity barcodeEntity = barcodeService.getOne(barcodeWrapper);
            if (barcodeEntity != null) {
                continue;
            }
            String workOrderNum = markingMachineDO.getReadyBarcode().substring(0, markingMachineDO.getReadyBarcode().length() - 13);
            // 获取工位
            Integer fid = commonService.getFidWhichBindSensor(jsonDataEntity, workOrderNum);
            // 插入条码数据
            barcodeList.add(WorkOrderBarcodeEntity.builder()
                    .barcodeSet(markingMachineDO.getBoardid())
                    .workOrderNum(workOrderNum)
                    .barcode(markingMachineDO.getReadyBarcode())
                    .inputFid(fid)
                    .inputTime(DateUtil.parse(markingMachineDO.getTime(), DateUtil.DATETIME_FORMAT))
                    .build());
            // 插入到流水码表
            try {
                productFlowCodeService.analysisCode(markingMachineDO.getReadyBarcode(), ProductFlowCodeTypeEnum.FINISHED_PRODUCT_CODE.getCode(), workOrderNum);
            } finally {
                // 获取sensorValue值，推送数据
                pushData(jsonDataEntity, markingMachineDO, sensorValueList, ENAME, NAME);
                workOrderSet.add(workOrderNum);
            }
        }
        // 批量保存条码数据
        barcodeService.saveBatch(barcodeList);

        //处理工单投入数
        for (String workOrder : workOrderSet) {
            WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrder);

            LambdaUpdateWrapper<WorkOrderBarcodeEntity> barcodeWrapper = new LambdaUpdateWrapper<>();
            barcodeWrapper.eq(WorkOrderBarcodeEntity::getWorkOrderNum, workOrderEntity.getWorkOrderNumber())
                    .isNotNull(WorkOrderBarcodeEntity::getInputTime);
            long count = barcodeService.count(barcodeWrapper);

            WorkOrderEntity build = WorkOrderEntity.builder()
                    .workOrderId(workOrderEntity.getWorkOrderId())
                    .inputTotal((double) count).build();
            workOrderService.updateById(build);
        }
    }

    /**
     * 推送数据
     *
     * @param
     * @return
     */
    private void pushData(JsonObjectEntity jsonDataEntity, MarkingMachineDO markingMachineDO,
                          List<SensorValueTemplate> sensorValueList, String ename, String name) {
        // 获取sensorValue值
        sensorValueList.add(SensorValueTemplate.builder()
                .ename(ename).name(name).value(markingMachineDO.getReadyBarcode()).build());
        String sensorValue = JSONObject.toJSONString(sensorValueList);
        SensorEntity markingMachineEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.MARKING_MACHINE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.MARKING_MACHINE.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(markingMachineEntity);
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
