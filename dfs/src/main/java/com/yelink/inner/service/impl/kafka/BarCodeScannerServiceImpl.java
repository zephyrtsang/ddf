package com.yelink.inner.service.impl.kafka;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.code.CodeReportAttributeEnum;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.service.code.CodeTargetRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.target.TargetDictService;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeRecordStateEnum;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeTargetRecordEntity;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.SensorDataByKafkaService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Service("barCodeScanner")
public class BarCodeScannerServiceImpl implements SensorDataByKafkaService {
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
  private CraftProcedureService craftProcedureService;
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

                ProductFlowCodeEntity productFlowCodeEntity = productFlowCodeService.analysisCode(codeNumber, ProductFlowCodeTypeEnum.PRODUCT_FLOW_CODE.getCode(), null);
                FacilitiesEntity facilitiesEntity = facilitiesService.getFacByEui(jsonDataEntity.getDevName());
                String lineName = productionLineService.getById(facilitiesEntity.getProductionLineId()).getName();
                List<CraftProcedureEntity> craftProcedureEntityList= craftProcedureService.getCraftProcedureListByFidAndWorkOrder(facilitiesEntity.getFid(),productFlowCodeEntity.getRelationNumber());
               Integer produreId = null;
               if(!CollectionUtils.isEmpty(craftProcedureEntityList)){
                   produreId=craftProcedureEntityList.get(0).getId();
               }
               //有记录就不添加
//                Long count = productFlowCodeRecordService.lambdaQuery().eq(ProductFlowCodeRecordEntity::getProductFlowCode,productFlowCodeEntity.getProductFlowCode())
//                        .eq(ProductFlowCodeRecordEntity::getProdureId,produreId).eq(ProductFlowCodeRecordEntity::getReportFacId,facilitiesEntity.getFid()).count();
//               if(count>0){
//                   return;
//               }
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
                        .produreId(produreId)
//                        .produreName()
                        .materialName(productFlowCodeEntity.getMaterialName())
                        .materialCode(productFlowCodeEntity.getMaterialCode())
                        .reportTime(jsonDataEntity.getDate())
//                        .deviceId()
                        .reportAttribute(CodeReportAttributeEnum.AUTO_REPORT.getCode())
                        .state(ProductFlowCodeRecordStateEnum.COMPLETE.getCode())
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
                //刷新投入产出时间
                productFlowCodeService.refreshReportTime(productFlowCodeEntity,jsonDataEntity.getDate());
                //完成工单报工
                codeRecordId = productFlowCodeRecordEntity.getId();
                //工单
                if (productFlowCodeEntity.getType() == ProductFlowCodeTypeEnum.PRODUCT_FLOW_CODE.getCode()) {
                    //报工
                    if (facilitiesEntity.getIsCheck() == 1) {
                        // 刷新工单报工
                        productFlowCodeRecordService.reportLineMca(productFlowCodeEntity.getRelationNumber(),productFlowCodeRecordEntity.getReportTime());
                    }
                    if (facilitiesEntity.getIsInput()) {
                        //刷新投入数
                        productFlowCodeRecordService.inputLine(productFlowCodeEntity.getRelationNumber(),productFlowCodeRecordEntity.getReportTime());
                    }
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
