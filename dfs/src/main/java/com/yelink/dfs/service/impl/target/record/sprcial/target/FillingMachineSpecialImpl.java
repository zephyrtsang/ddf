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
 * @description: 灌装机特殊指标计算
 * @time 2021/7/5 11:05
 */
@Slf4j
@AllArgsConstructor
@Service(ModelConstant.SPECIAL + ModelConstant.FILLING_MACHINE)
public class FillingMachineSpecialImpl implements ModelSpecialService {
    private SpecialTargetCommon specialTargetCommon;

    @Override
    public void deal(RecordYzjSpecialTargetEntity recordYzjSpecialTargetEntity, List<RecordManualCollectionEntity> manualCollectionEntities) {
        //灌装机
        //生产数量productionQuantity
        Double productionQuantity = 0.0;
        //合格品数qualified
        Double qualified = 0.0;
        //装量Load
        Double load = 0.0;
        int loadTotal = 0;
        //求出各个需要指标的和
        for (RecordManualCollectionEntity manualCollectionEntity : manualCollectionEntities) {
            JSONArray jsonArray = JSONArray.parseArray(manualCollectionEntity.getReportContent());
            List<RecordManualCollectionDTO> dtos = JSON.parseArray(jsonArray.toJSONString(), RecordManualCollectionDTO.class);
            for (RecordManualCollectionDTO dto : dtos) {
                //生产数量productionQuantity
                if (ManualTargetConst.PRODUCTION_QUANTITY.equals(dto.getEname())) {
                    productionQuantity += dto.getValue();
                }
                //合格品数qualified
                if (ManualTargetConst.QUALIFIED.equals(dto.getEname())) {
                    qualified += dto.getValue();
                }
                //装量Load
                if (ManualTargetConst.LOAD.equals(dto.getEname())) {
                    load += dto.getValue();
                    loadTotal++;
                }
            }
        }
        //拿到各个特殊指标的值并插入记录
        //灌封得率  pottingYield  合格品数/生产数量   qualified/productionQuantity
        Double pottingYield = qualified / productionQuantity;
        recordYzjSpecialTargetEntity.setTargetName(TargetSpecialEnum.POTTING_YIELD.getEname());
        recordYzjSpecialTargetEntity.setValue(pottingYield);
        specialTargetCommon.insertSpecialTarget(recordYzjSpecialTargetEntity);

        //灌封平均装量  pottingAverageAmount
        Double pottingAverageAmount = load / loadTotal;
        recordYzjSpecialTargetEntity.setTargetName(TargetSpecialEnum.POTTING_AVERAGE_AMOUNT.getEname());
        recordYzjSpecialTargetEntity.setValue(pottingAverageAmount);
        specialTargetCommon.insertSpecialTarget(recordYzjSpecialTargetEntity);
    }
}
