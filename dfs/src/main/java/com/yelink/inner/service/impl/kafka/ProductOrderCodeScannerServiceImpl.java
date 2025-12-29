package com.yelink.inner.service.impl.kafka;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.code.CodeReportAttributeEnum;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.OldTargetAlarmTypeEnum;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.ModelSnapshot;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.code.CodeTargetRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfs.service.target.TargetDictService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeTargetRecordEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.SensorDataByKafkaService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 流水码扫码机设备
 *
 * @author huangxiaocheng
 * @Date 2021/8/4 10:27
 */
@Slf4j
@AllArgsConstructor
@Service("productOrderCodeScanner")
public class ProductOrderCodeScannerServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private ProductFlowCodeService productFlowCodeService;
    @Autowired
    private ProductFlowCodeRecordService productFlowCodeRecordService;
    @Autowired
    private ProductionLineService productionLineService;
    @Autowired
    private FacilitiesService facilitiesService;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private TargetDictService targetDictService;
    @Autowired
    private CodeTargetRecordService codeTargetRecordService;
    @Autowired
    private OrderWorkOrderService orderWorkOrderService;
    @Autowired
    private AlarmService alarmService;
    @Autowired
    protected WorkPropertise workProperties;
    @Autowired
    private ModelService modelService;
    @Autowired
    private MessagePushToKafkaService messagePushToKafkaService;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        //处理参数
        String sensorValue = kafkaCommonMethod.getSensorValueByTargetModel(jsonDataEntity);
        // 构造SensorEntity对象
        SensorEntity sensorEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.BAR_CODE_SCANNER.getCode())
                .sensorTypeName(SensorTypeCodeEnum.BAR_CODE_SCANNER.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送到数据库的sensor表
        sensorHandler.accessOrMeasure(sensorEntity);
        // 推送到redis队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        dealBarCode(jsonDataEntity);

    }


    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
    }

    /**
     * 处理条码信息
     *
     * @param jsonDataEntity
     */
    private void dealBarCode(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        Integer codeRecordId = null;
        List<CodeTargetRecordEntity> codeTargetRecordEntityList = new ArrayList<>();
        for (Map.Entry<String, Object> stringObjectEntry : params.entrySet()) {
            if (SensorParamEnum.QR_CODE.getEname().equals(stringObjectEntry.getKey())) {
                String codeNumber = stringObjectEntry.getValue().toString();


                ProductFlowCodeEntity productFlowCodeEntity = productFlowCodeService.analysisCode(codeNumber, ProductFlowCodeTypeEnum.ORDER_PRODUCT_CODE.getCode(), null);
                List<WorkOrderEntity> workOrderEntityList = orderWorkOrderService.listWorkOrderByOrderNumber(productFlowCodeEntity.getRelationNumber());
                if (CollectionUtils.isEmpty(workOrderEntityList)) {
                    throw new ResponseException("无对应生产工单");
                }
                FacilitiesEntity facilitiesEntity = facilitiesService.getFacByEui(jsonDataEntity.getDevName());
                String lineName = productionLineService.getById(facilitiesEntity.getProductionLineId()).getName();
                String workOrderNumber = null;
                for (WorkOrderEntity workOrderEntityTemp : workOrderEntityList) {
                    if (facilitiesEntity.getProductionLineId().equals(workOrderEntityTemp.getLineId())) {
                        workOrderNumber = workOrderEntityTemp.getWorkOrderNumber();
                    }
                }
                if (StringUtils.isBlank(workOrderNumber)) {
                    //增加告警
                    ModelSnapshot fobSnapshot = modelService.getModel(ModelSnapshot.builder().fid(facilitiesEntity.getFid()).build());
                    alarmService.dealDesAlarm("该工位无对应可生产工单", OldTargetAlarmTypeEnum.MANUFACTURE_ALARM, fobSnapshot);
                    throw new ResponseException("该工位无对应可生产工单");
                }

                //添加扫码记录
                ProductFlowCodeRecordEntity productFlowCodeRecordEntity = ProductFlowCodeRecordEntity.builder()
                        .productFlowCode(productFlowCodeEntity.getProductFlowCode())
                        .relationNumber(workOrderNumber)
                        .productOrderNumber(productFlowCodeEntity.getRelationNumber())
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
//                        .deviceId()
                        .reportAttribute(CodeReportAttributeEnum.AUTO_REPORT.getCode())
                        .isReport(false)
                        .isInput(false)
                        .build();
                //报工
                if (facilitiesEntity.getIsCheck() == 1) {
                    productFlowCodeRecordEntity.setIsReport(true);
                }
                if (facilitiesEntity.getIsInput()) {
                    //刷新投入数
                    productFlowCodeRecordEntity.setIsInput(true);
                }
                productFlowCodeRecordService.save(productFlowCodeRecordEntity);
                //完成工单报工
                codeRecordId = productFlowCodeRecordEntity.getId();
                //工单
                //报工
                if (facilitiesEntity.getIsCheck() == 1) {
                    // 刷新工单报工
                    productFlowCodeRecordService.reportLineMca(workOrderNumber,productFlowCodeRecordEntity.getReportTime());
                }
                if (facilitiesEntity.getIsInput()) {
                    //刷新投入数
                    productFlowCodeRecordService.inputLine(workOrderNumber,productFlowCodeRecordEntity.getReportTime());
                }
            } else {
                TargetDictEntity targetDictEntity = targetDictService.getByTargetName(stringObjectEntry.getKey());
                CodeTargetRecordEntity codeTargetRecordEntity = CodeTargetRecordEntity.builder()
                        .targetEname(stringObjectEntry.getKey()).targetName(targetDictEntity == null ? null : targetDictEntity.getTargetCnname())
                        .unit(targetDictEntity == null ? null : targetDictEntity.getUnit()).value(stringObjectEntry.getValue().toString()).build();
                codeTargetRecordEntityList.add(codeTargetRecordEntity);
            }
        }
        //添加关联指标
        if (codeRecordId != null && !CollectionUtils.isEmpty(codeTargetRecordEntityList)) {
            for (CodeTargetRecordEntity codeTargetRecordEntity : codeTargetRecordEntityList) {
                codeTargetRecordEntity.setCodeRecordId(codeRecordId);
            }
            codeTargetRecordService.saveBatch(codeTargetRecordEntityList);
        }
    }

}
