package com.yelink.dfs.service.impl.target.record.sprcial.target;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yelink.dfs.constant.model.ModelConstant;
import com.yelink.dfs.constant.target.ManualTargetConst;
import com.yelink.dfs.constant.target.TargetSpecialEnum;
import com.yelink.dfs.entity.target.dto.RecordManualCollectionDTO;
import com.yelink.dfs.entity.target.record.RecordManualCollectionEntity;
import com.yelink.dfs.entity.target.record.RecordYzjSpecialTargetEntity;
import com.yelink.dfs.service.target.record.ModelSpecialService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author huangxiaocheng
 * @description: 灯检机特殊指标计算
 * @time 2021/7/5 11:05
 */
@Slf4j
@AllArgsConstructor
@Service(ModelConstant.SPECIAL + ModelConstant.LAMP_INSPECTION_MACHINE)
public class LampInspectionMachineSpecialImpl implements ModelSpecialService {
    private SpecialTargetCommon specialTargetCommon;

    @Override
    public void deal(RecordYzjSpecialTargetEntity recordYzjSpecialTargetEntity, List<RecordManualCollectionEntity> manualCollectionEntities) {
        //灯检机
        //生产数量productionQuantity
        Double productionQuantity = 0.0;
        //灯检得率lampDetectionRate
        Double lampDetectionRate = 0.0;
        //严重缺陷seriousDisadvantage
        Double seriousDisadvantage = 0.0;
        //一般缺陷generalDefects
        Double generalDefects = 0.0;
        //可见异物visibleForeignBody
        Double visibleForeignBody = 0.0;
        //焦头 burntHead
        Double burntHead = 0.0;
        //封口 seal
        Double seal = 0.0;
        //畸形瓶 malformedBottle
        Double malformedBottle = 0.0;
        //结石 stone
        Double stone = 0.0;
        //气泡线 bubbleLine
        Double bubbleLine = 0.0;
        //求出各个需要指标的和
        for (RecordManualCollectionEntity manualCollectionEntity : manualCollectionEntities) {
            JSONArray jsonArray = JSONArray.parseArray(manualCollectionEntity.getReportContent());
            List<RecordManualCollectionDTO> dtos = JSON.parseArray(jsonArray.toJSONString(), RecordManualCollectionDTO.class);
            for (RecordManualCollectionDTO dto : dtos) {
                //生产数量productionQuantity
                if (ManualTargetConst.PRODUCTION_QUANTITY.equals(dto.getEname())) {
                    productionQuantity += dto.getValue();
                }
                //灯检得率lampDetectionRate
                if (ManualTargetConst.LAMP_DETECTION_RATE.equals(dto.getEname())) {
                    lampDetectionRate += dto.getValue();
                }
                //严重缺陷seriousDisadvantage
                if (ManualTargetConst.SERIOUS_DISADVANTAGE.equals(dto.getEname())) {
                    seriousDisadvantage += dto.getValue();
                }
                //一般缺陷generalDefects
                if (ManualTargetConst.GENERAL_DEFECTS.equals(dto.getEname())) {
                    generalDefects += dto.getValue();
                }
                //可见异物visibleForeignBody
                if (ManualTargetConst.VISIBLE_FOREIGN_BODY.equals(dto.getEname())) {
                    visibleForeignBody += dto.getValue();
                }
                //焦头 burntHead
                if (ManualTargetConst.BURNT_HEAD.equals(dto.getEname())) {
                    burntHead += dto.getValue();
                }
                //封口 seal
                if (ManualTargetConst.SEAL.equals(dto.getEname())) {
                    seal += dto.getValue();
                }
                //畸形瓶 malformedBottle
                if (ManualTargetConst.MALFORMED_BOTTLE.equals(dto.getEname())) {
                    malformedBottle += dto.getValue();
                }
                //结石 stone
                if (ManualTargetConst.STONE.equals(dto.getEname())) {
                    stone += dto.getValue();
                }
                //气泡线 bubbleLine
                if (ManualTargetConst.BUBBLE_LINE.equals(dto.getEname())) {
                    bubbleLine += dto.getValue();
                }
            }
        }
        //灯检得率  lightInspectionRate
        recordYzjSpecialTargetEntity.setTargetName(TargetSpecialEnum.LIGHT_INSPECTION_RATE.getEname());
        recordYzjSpecialTargetEntity.setValue(lampDetectionRate);
        specialTargetCommon.insertSpecialTarget(recordYzjSpecialTargetEntity);
        //灯检严重缺陷率  lampSeriousDefectRate
        Double lampSeriousDefectRate = seriousDisadvantage / productionQuantity;
        recordYzjSpecialTargetEntity.setTargetName(TargetSpecialEnum.LAMP_SERIOUS_DEFECT_RATE.getEname());
        recordYzjSpecialTargetEntity.setValue(lampSeriousDefectRate);
        specialTargetCommon.insertSpecialTarget(recordYzjSpecialTargetEntity);
        //灯检一般缺陷率  lampGeneralDefectRate  一般缺陷/生产数量
        Double lampGeneralDefectRate = generalDefects / productionQuantity;
        recordYzjSpecialTargetEntity.setTargetName(TargetSpecialEnum.LAMP_GENERAL_DEFECT_RATE.getEname());
        recordYzjSpecialTargetEntity.setValue(lampGeneralDefectRate);
        specialTargetCommon.insertSpecialTarget(recordYzjSpecialTargetEntity);
        //灯检可见异物合格率 lampImpuritiesQualification  可见异物/生产数量
        Double lampImpuritiesQualification = visibleForeignBody / productionQuantity;
        recordYzjSpecialTargetEntity.setTargetName(TargetSpecialEnum.LAMP_IMPURITIES_QUALIFICATION.getEname());
        recordYzjSpecialTargetEntity.setValue(lampImpuritiesQualification);
        specialTargetCommon.insertSpecialTarget(recordYzjSpecialTargetEntity);

        //焦头 burntHead
        recordYzjSpecialTargetEntity.setTargetName(TargetSpecialEnum.BURNT_HEAD.getEname());
        recordYzjSpecialTargetEntity.setValue(burntHead);
        specialTargetCommon.insertSpecialTarget(recordYzjSpecialTargetEntity);
        //封口 seal
        recordYzjSpecialTargetEntity.setTargetName(TargetSpecialEnum.SEAL.getEname());
        recordYzjSpecialTargetEntity.setValue(seal);
        specialTargetCommon.insertSpecialTarget(recordYzjSpecialTargetEntity);
        //畸形瓶 malformedBottle
        recordYzjSpecialTargetEntity.setTargetName(TargetSpecialEnum.MALFORMED_BOTTLE.getEname());
        recordYzjSpecialTargetEntity.setValue(malformedBottle);
        specialTargetCommon.insertSpecialTarget(recordYzjSpecialTargetEntity);
        //结石 stone
        recordYzjSpecialTargetEntity.setTargetName(TargetSpecialEnum.STONE.getEname());
        recordYzjSpecialTargetEntity.setValue(stone);
        specialTargetCommon.insertSpecialTarget(recordYzjSpecialTargetEntity);
        //气泡线 bubbleLine
        recordYzjSpecialTargetEntity.setTargetName(TargetSpecialEnum.BUBBLE_LINE.getEname());
        recordYzjSpecialTargetEntity.setValue(bubbleLine);
        specialTargetCommon.insertSpecialTarget(recordYzjSpecialTargetEntity);

    }
}
