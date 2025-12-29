package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.defect.DateRangeConstant;
import com.yelink.dfs.entity.statement.dto.SaleOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsByCustomerVO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsByMaterialVO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsBySalesmanCustomerVO;
import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderMaterialDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsSaleOrderMaterialDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsSaleOrderMaterialDailyService;
import com.yelink.dfscommon.entity.ams.dto.SaleOrderVO;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsSaleOrderMaterialDailyServiceImpl extends ServiceImpl<MetricsSaleOrderMaterialDailyMapper, MetricsSaleOrderMaterialDailyEntity> implements MetricsSaleOrderMaterialDailyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsSaleOrderMaterialDailyEntity> results, Date recordDate) {
        Map<Integer, MetricsSaleOrderMaterialDailyEntity> materialIdResultMap = results.stream().collect(Collectors.toMap(MetricsSaleOrderMaterialDailyEntity::getSaleOrderMaterialId, Function.identity()));
        List<MetricsSaleOrderMaterialDailyEntity> oldResults = lambdaQuery()
                .in(MetricsSaleOrderMaterialDailyEntity::getSaleOrderMaterialId, materialIdResultMap.keySet())
                .eq(MetricsSaleOrderMaterialDailyEntity::getRecordDate, recordDate)
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            for(MetricsSaleOrderMaterialDailyEntity oldResult: oldResults) {
                MetricsSaleOrderMaterialDailyEntity newResult = materialIdResultMap.get(oldResult.getSaleOrderMaterialId());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            }
        }
        saveOrUpdateBatch(results);
    }

    @Override
    public Page<SaleOrderTotalStatisticsByMaterialVO> listSaleOrderStatisticsByMaterial(SaleOrderTotalStatisticsSelectDTO selectDTO) {

        Page<SaleOrderTotalStatisticsByMaterialVO> page = new Page();
        page.setCurrent(selectDTO.getCurrent());
        page.setSize(selectDTO.getSize());
        convertDateStartAndEnd(selectDTO);
        Page<SaleOrderTotalStatisticsByMaterialVO> result = this.baseMapper.listGroupMaterial(page, selectDTO);
        if (result.getTotal() == 0) {
            return result;
        }
        result.getRecords().stream().forEach(item -> {
            item.setQualifiedRateValue(MathUtil.divideDouble(item.getProduceQuantity(),item.getProduceQuantity()+item.getUnqualifiedQuantity(),3)*100);
            item.setQualifiedRate(item.getQualifiedRateValue()+"%");
        });
        return result;
    }

    @Override
    public Page<SaleOrderTotalStatisticsBySalesmanCustomerVO> listSaleOrderStatisticsBySalesmanCustomer(SaleOrderTotalStatisticsSelectDTO selectDTO) {
        Page<SaleOrderTotalStatisticsBySalesmanCustomerVO> page = new Page();
        page.setCurrent(selectDTO.getCurrent());
        page.setSize(selectDTO.getSize());
        convertDateStartAndEnd(selectDTO);
        return this.baseMapper.listGroupSalesmanCustomer(page, selectDTO);
    }

    @Override
    public Page<SaleOrderTotalStatisticsByCustomerVO> listSaleOrderStatisticsByCustomer(SaleOrderTotalStatisticsSelectDTO selectDTO) {
        Page<SaleOrderTotalStatisticsByCustomerVO> page = new Page();
        page.setCurrent(selectDTO.getCurrent());
        page.setSize(selectDTO.getSize());
        convertDateStartAndEnd(selectDTO);
        return this.baseMapper.listGroupCustomer(page, selectDTO);
    }

    private void convertDateStartAndEnd(SaleOrderTotalStatisticsSelectDTO selectDTO) {
        String dateRange = selectDTO.getDateRange();
        if (StringUtils.isNotBlank(dateRange)) {
            String start = null, end = null;
            if (DateRangeConstant.TODAY.equals(dateRange)) {
                start = LocalDateTime.of(LocalDate.now(), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
                end = LocalDateTime.of(LocalDate.now(), LocalTime.MAX).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            }
            if (DateRangeConstant.YESTERDAY.equals(dateRange)) {
                start = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
                end = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MAX).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            }
            if (DateRangeConstant.LAST_SEVEN_DAYS.equals(dateRange)) {
                start = LocalDateTime.of(LocalDate.now().minusDays(7), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
                end = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MAX).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            }
            if (DateRangeConstant.LAST_THIRTY_DAYS.equals(dateRange)) {
                start = LocalDateTime.of(LocalDate.now().minusDays(30), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
                end = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MAX).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            }
            selectDTO.setRecordDateStart(start);
            selectDTO.setRecordDateEnd(end);
        }
    }
}
