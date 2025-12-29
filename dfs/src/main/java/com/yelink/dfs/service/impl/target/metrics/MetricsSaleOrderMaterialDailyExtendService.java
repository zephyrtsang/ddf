package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.datax.DataxSaleOrderEntity;
import com.yelink.dfs.entity.datax.DataxSaleOrderMaterialEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderMaterialDailyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsSaleOrderMaterialDailyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsSaleOrderMaterialDailySelectDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsSaleOrderMaterialMonthDTO;
import com.yelink.dfs.mapper.target.metrics.MetricsSaleOrderMaterialDailyMapper;
import com.yelink.dfs.open.v1.ocs.dto.WorkOrderScreenSelectDTO;
import com.yelink.dfs.service.datax.DataxSaleOrderMaterialService;
import com.yelink.dfs.service.datax.DataxSaleOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsSaleOrderMaterialDailyService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsSaleOrderMaterialDailyExtendService{

    private MetricsSaleOrderMaterialDailyService metricsSaleOrderMaterialDailyService;
    private MetricsSaleOrderMaterialDailyMapper metricsSaleOrderMaterialDailyMapper;
    private DataxSaleOrderService dataxSaleOrderService;
    private DataxSaleOrderMaterialService dataxSaleOrderMaterialService;
    private MaterialService materialService;

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    public Page<MetricsSaleOrderMaterialDailyEntity> pageList(MetricsSaleOrderMaterialDailySelectDTO selectDTO) {
        List<String> materialCodes = null;
        if (StringUtils.isNotBlank(selectDTO.getMaterialName())) {
            materialCodes = materialService.lambdaQuery()
                    .select(MaterialEntity::getCode)
                    .like(MaterialEntity::getName, selectDTO.getMaterialName())
                    .list().stream().map(MaterialEntity::getCode).collect(Collectors.toList());
        }
        Page<MetricsSaleOrderMaterialDailyEntity> page = metricsSaleOrderMaterialDailyService.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getMaterialCode()), MetricsSaleOrderMaterialDailyEntity::getMaterialCode, selectDTO.getMaterialCode())
                .like(StringUtils.isNotBlank(selectDTO.getSaleOrderNumber()), MetricsSaleOrderMaterialDailyEntity::getSaleOrderNumber, selectDTO.getSaleOrderNumber())
                .in(!CollectionUtils.isEmpty(materialCodes), MetricsSaleOrderMaterialDailyEntity::getMaterialCode, materialCodes)
                .between(Objects.nonNull(selectDTO.getRecordDateStartTime()) && Objects.nonNull(selectDTO.getRecordDateEndTime()),
                        MetricsSaleOrderMaterialDailyEntity::getRecordDate, selectDTO.getRecordDateStartTime(), selectDTO.getRecordDateEndTime())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    public List<MetricsSaleOrderMaterialDailyExportDTO> convertToExportDTO(List<MetricsSaleOrderMaterialDailyEntity> records) {
        if (org.apache.commons.collections.CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        Set<String> codes = records.stream().map(MetricsSaleOrderMaterialDailyEntity::getMaterialCode).collect(Collectors.toSet());
        Map<String, String> codeNameMap = materialService.getMaterialCodeNameMap(new ArrayList<>(codes));

        List<MetricsSaleOrderMaterialDailyExportDTO> exportList = records.stream().map(res -> MetricsSaleOrderMaterialDailyExportDTO.builder()
                .recordDate(res.getRecordDate())
                .saleOrderNumber(res.getSaleOrderNumber())
                .saleOrderMaterialId(res.getSaleOrderMaterialId())
                .materialCode(res.getMaterialCode())
                .materialName(codeNameMap.get(res.getMaterialCode()))
                .planQuantity(res.getPlanQuantity())
                .produceQuantity(res.getProduceQuantity())
                .unqualifiedQuantity(res.getUnqualifiedQuantity())
                .qualifiedRate(res.getQualifiedRate())
                .unqualifiedRecordQuantity(res.getUnqualifiedRecordQuantity())
                .unqualifiedRecordItemQuantity(res.getUnqualifiedRecordItemQuantity())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }

    public Page<MetricsSaleOrderMaterialMonthDTO> getSaleMonthProductionProgress(WorkOrderScreenSelectDTO selectDTO) {
        //通过状态查询销售订单
        if (!Objects.isNull(selectDTO.getStates())) {
            List<Integer> collect = Arrays.stream(selectDTO.getStates().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            List<DataxSaleOrderEntity> list = dataxSaleOrderService.lambdaQuery().in(DataxSaleOrderEntity::getState, collect).list();
            if (CollectionUtils.isEmpty(list)) {
                List<Integer> collect1 = list.stream().map(DataxSaleOrderEntity::getSaleOrderId).collect(Collectors.toList());
                selectDTO.setSaleOrderIds(collect1);
            }
        }
        //获取当月第一天
        Date date = new Date();
        String stringFirstDayDateOfMonth = DateUtil.getStringFirstDayDateOfMonth(date);
        selectDTO.setReportDate(stringFirstDayDateOfMonth);
        Integer current = selectDTO.getCurrent() == null ? 1 : selectDTO.getCurrent();
        Integer size = selectDTO.getSize() == null ? 1 : selectDTO.getSize();
        Page<MetricsSaleOrderMaterialDailyEntity> page = new Page<>(current, size);
        Page<MetricsSaleOrderMaterialDailyEntity> saleMonthProductionProgress = metricsSaleOrderMaterialDailyMapper.getSaleMonthProductionProgress(page, selectDTO);
        if (CollectionUtils.isEmpty(saleMonthProductionProgress.getRecords())) {
            return new Page<>();
        }
        List<MetricsSaleOrderMaterialMonthDTO> metricsSaleOrderMaterialMonthDTOS = new ArrayList<>();
        for (MetricsSaleOrderMaterialDailyEntity metricsSaleOrderMaterialDailyEntity : saleMonthProductionProgress.getRecords()) {
            DataxSaleOrderMaterialEntity one = dataxSaleOrderMaterialService.lambdaQuery().eq(DataxSaleOrderMaterialEntity::getSaleOrderId, metricsSaleOrderMaterialDailyEntity.getSaleOrderId())
                    .eq(DataxSaleOrderMaterialEntity::getMaterialCode, metricsSaleOrderMaterialDailyEntity.getMaterialCode()).one();
            DataxSaleOrderEntity one1 = dataxSaleOrderService.lambdaQuery().eq(DataxSaleOrderEntity::getSaleOrderId, metricsSaleOrderMaterialDailyEntity.getSaleOrderId()).one();
            MetricsSaleOrderMaterialMonthDTO metricsSaleOrderMaterialMonthDTO = MetricsSaleOrderMaterialMonthDTO.setSaleOrderMaterial(metricsSaleOrderMaterialDailyEntity, one, one1);
            metricsSaleOrderMaterialMonthDTOS.add(metricsSaleOrderMaterialMonthDTO);
        }
        Page<MetricsSaleOrderMaterialMonthDTO> monthDTOPage = new Page<>(current, size);
        monthDTOPage.setRecords(metricsSaleOrderMaterialMonthDTOS);
        monthDTOPage.setTotal(page.getTotal());
        return monthDTOPage;
    }

}
