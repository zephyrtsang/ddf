package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderHourlyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrderHourlyDeltaDTO;
import com.yelink.dfs.mapper.target.metrics.MetricsWorkOrderHourlyMapper;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderHourlyService;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsWorkOrderHourlyServiceImpl extends ServiceImpl<MetricsWorkOrderHourlyMapper, MetricsWorkOrderHourlyEntity> implements MetricsWorkOrderHourlyService {


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void updateDelta(MetricsWorkOrderHourlyDeltaDTO newDelta) {
        if(newDelta == null) {
            return;
        }
        MetricsWorkOrderHourlyEntity one = lambdaQuery()
                .eq(MetricsWorkOrderHourlyEntity::getWorkOrderNumber, newDelta.getWorkOrderNumber())
                .eq(MetricsWorkOrderHourlyEntity::getRecordTime, newDelta.getRecordTime())
                .last("limit 1 ")
                .one();
        if(one == null) {
            return;
        }
        double produceQuantity = one.getProduceQuantity() + newDelta.getDeltaProduceQuantity();
        double unqualifiedQuantity = one.getUnqualifiedQuantity() + newDelta.getDeltaUnqualifiedQuantity();
        double directAccessQuantity = one.getDirectAccessQuantity() + newDelta.getDeltaProduceQuantity();
        double inputQuantity = one.getInputQuantity();
        one.setProduceQuantity(produceQuantity);
        one.setUnqualifiedQuantity(unqualifiedQuantity);
        one.setDirectAccessQuantity(directAccessQuantity);
        one.setQualifiedRate(NullableDouble.of(produceQuantity).div(produceQuantity + unqualifiedQuantity).cal());
        one.setMakingQuantity(inputQuantity - produceQuantity);
        one.setTime(new Date());
        updateById(one);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void removeTransactional(String workOrderNumber) {
        this.lambdaUpdate().eq(MetricsWorkOrderHourlyEntity::getWorkOrderNumber, workOrderNumber).remove();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void batchSaveTransactional(List<MetricsWorkOrderHourlyEntity> metricsWorkOrderHourlyEntities) {
        this.saveBatch(metricsWorkOrderHourlyEntities);
    }

}
