package com.yelink.dfs.service.impl.valuation;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.target.metrics.MetricsValuationCalEntity;
import com.yelink.dfs.entity.valuation.ValuationConfigEntity;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.List;
import java.util.Map;

/**
 * 计价方式-计数 配置的映射器
 * @author idea
 */
@Data
@Builder
@ToString
public class CalWorkOrderProcedureMap {

    private Map<String, WorkOrderEntity> workOrderMap;

    private Map<String, MaterialEntity> materialCodeMap;

    private Map<String, List<MetricsValuationCalEntity>> existsCalRecordMap;

    private Map<String, ValuationConfigEntity> workOrderConfigMap;

    private Map<Integer, ValuationConfigEntity> craftProcedureIdConfigMap;

    public ValuationConfigEntity selectCountConfig(String workOrderNumber, Integer craftProcedureId) {
        // 先查工单（物料）的
        ValuationConfigEntity config = workOrderConfigMap.get(workOrderNumber);
        if(config != null) {
            return config;
        }
        return craftProcedureIdConfigMap.get(craftProcedureId);
    }
}
