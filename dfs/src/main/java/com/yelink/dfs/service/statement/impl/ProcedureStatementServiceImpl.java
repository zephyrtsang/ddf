package com.yelink.dfs.service.statement.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.statement.dto.ProcedureStatementSelectDTO;
import com.yelink.dfs.entity.statement.vo.ProcedureStatementVO;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderProcedureEntity;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderInterface;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.statement.ProcedureStatementService;
import com.yelink.dfs.service.target.metrics.MetricsProductOrderProcedureService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderMaterialEntity;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: 统计业务层
 * @author: shuang
 * @time: 2020/6/30
 */
@Service
@AllArgsConstructor
public class ProcedureStatementServiceImpl implements ProcedureStatementService {

    private ExtProductOrderInterface productOrderInterface;
    private MetricsProductOrderProcedureService metricsProductOrderProcedureService;
    private WorkOrderService workOrderService;

    @Override
    public Page<ProcedureStatementVO> getList(ProcedureStatementSelectDTO selectDTO) {
        Page<MetricsProductOrderProcedureEntity> page = getRecordProductOrderPage(selectDTO);

        List<String> productOrderNumbers = page.getRecords().stream().map(MetricsProductOrderProcedureEntity::getProductOrderNumber).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(productOrderNumbers)) {
            return new Page<>();
        }
        //筛选条件
        List<MetricsProductOrderProcedureEntity> list = metricsProductOrderProcedureService.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getSaleOrderNumber()), MetricsProductOrderProcedureEntity::getSaleOrderNumber, selectDTO.getSaleOrderNumber())
                .like(StringUtils.isNotBlank(selectDTO.getProductOrderNumber()), MetricsProductOrderProcedureEntity::getProductOrderNumber, selectDTO.getProductOrderNumber())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialCode()), MetricsProductOrderProcedureEntity::getMaterialCode, selectDTO.getMaterialCode())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialName()), MetricsProductOrderProcedureEntity::getMaterialName, selectDTO.getMaterialName())
                .like(StringUtils.isNotBlank(selectDTO.getLineName()), MetricsProductOrderProcedureEntity::getLineName, selectDTO.getLineName())
                .isNotNull(MetricsProductOrderProcedureEntity::getLineName)
                .isNotNull(MetricsProductOrderProcedureEntity::getProcedureName)
                .orderByDesc(MetricsProductOrderProcedureEntity::getTime)
                .in(MetricsProductOrderProcedureEntity::getProductOrderNumber, productOrderNumbers)
                .list();
        //聚合
        List<ProcedureStatementVO> statisticsEntities = setProcedureProgressString(list);
        Page<ProcedureStatementVO> page1 = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        page1.setRecords(statisticsEntities);
        return page1;
    }

    private List<ProcedureStatementVO> setProcedureProgressString(List<MetricsProductOrderProcedureEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        List<ProcedureStatementVO> statisticsEntities = new ArrayList<>();
        Map<String, List<MetricsProductOrderProcedureEntity>> productOrderNumberListMap = list.stream().collect(Collectors.groupingBy(MetricsProductOrderProcedureEntity::getProductOrderNumber));

        Map<String, ProductOrderEntity> productOrderNumberEntityMap = productOrderInterface.getListByProductOrderNumbers(new ArrayList<>(productOrderNumberListMap.keySet()))
                .stream().collect(Collectors.toMap(ProductOrderEntity::getProductOrderNumber, v -> v));
        for (Map.Entry<String, List<MetricsProductOrderProcedureEntity>> entry : productOrderNumberListMap.entrySet()) {
            ProductOrderEntity orderEntity = productOrderNumberEntityMap.get(entry.getKey());
            List<MetricsProductOrderProcedureEntity> entities = entry.getValue();
            Map<Integer, MetricsProductOrderProcedureEntity> procedureIdMap = entities.stream()
                    .filter(res -> Objects.nonNull(res.getProcedureId()))
                    .collect(Collectors.toMap(MetricsProductOrderProcedureEntity::getProcedureId, v -> v, (oldValue, newValue) -> newValue));

            List<CraftProcedureEntity> craftProcedures = workOrderService.listCraftProcedureByProductOrderId(orderEntity.getProductOrderId());
            List<ProcedureStatementVO.ProcedureVO> procedureProcessList = new ArrayList<>();
            for (CraftProcedureEntity procedure : craftProcedures) {
                MetricsProductOrderProcedureEntity entity = procedureIdMap.get(procedure.getProcedureId());
                procedureProcessList.add(ProcedureStatementVO.ProcedureVO.builder()
                        .procedureName(procedure.getProcedureName())
                        .planQuantity(Objects.isNull(entity) ? 0 : entity.getPlanQuantity())
                        .produceQuantity(Objects.isNull(entity) ? 0 : entity.getProduceQuantity())
                        .unqualifiedQuantity(Objects.isNull(entity) ? 0 : entity.getUnqualifiedQuantity())
                        .build());
            }

            MetricsProductOrderProcedureEntity productOrderProcedure = entities.get(0);
            String lineNames = entities.stream().map(MetricsProductOrderProcedureEntity::getLineName).filter(StringUtils::isNotBlank).distinct().collect(Collectors.joining(Constants.SEP));
            ProcedureStatementVO build = ProcedureStatementVO.builder()
                    .productOrderNumber(productOrderProcedure.getProductOrderNumber())
                    .saleOrderNumber(productOrderProcedure.getSaleOrderNumber())
                    .lineName(lineNames)
                    .materialCode(productOrderProcedure.getMaterialCode())
                    .materialName(productOrderProcedure.getMaterialName())
                    .procedureProcessList(procedureProcessList)
                    .build();
            ProductOrderMaterialEntity productOrderMaterial = orderEntity.getProductOrderMaterial();
            if (Objects.nonNull(productOrderMaterial)) {
                build.setPlanQuantity(productOrderMaterial.getPlanQuantity());
                build.setFinishCount(productOrderMaterial.getFinishCount());
                build.setProcedureProcess(productOrderMaterial.getProcedureProcess());
                build.setProcedureProgress(productOrderMaterial.getProcedureProcessDetail());
            }
            statisticsEntities.add(build);
        }
        return statisticsEntities;
    }

    /**
     * 获取分页的生产订单号
     *
     * @param selectDTO
     * @return
     */
    private Page<MetricsProductOrderProcedureEntity> getRecordProductOrderPage(ProcedureStatementSelectDTO selectDTO) {
        //筛选条件
        Page<MetricsProductOrderProcedureEntity> page = metricsProductOrderProcedureService.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getSaleOrderNumber()), MetricsProductOrderProcedureEntity::getSaleOrderNumber, selectDTO.getSaleOrderNumber())
                .like(StringUtils.isNotBlank(selectDTO.getProductOrderNumber()), MetricsProductOrderProcedureEntity::getProductOrderNumber, selectDTO.getProductOrderNumber())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialCode()), MetricsProductOrderProcedureEntity::getMaterialCode, selectDTO.getMaterialCode())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialName()), MetricsProductOrderProcedureEntity::getMaterialName, selectDTO.getMaterialName())
                .like(StringUtils.isNotBlank(selectDTO.getLineName()), MetricsProductOrderProcedureEntity::getLineName, selectDTO.getLineName())
                .isNotNull(MetricsProductOrderProcedureEntity::getLineName)
                .isNotNull(MetricsProductOrderProcedureEntity::getProcedureName)
                .orderByDesc(MetricsProductOrderProcedureEntity::getTime)
                .orderByDesc(MetricsProductOrderProcedureEntity::getId)
                .groupBy(MetricsProductOrderProcedureEntity::getProductOrderNumber)
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

}

