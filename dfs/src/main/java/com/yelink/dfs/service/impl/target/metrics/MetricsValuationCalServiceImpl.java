package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsValuationCalEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsValuationCalMapper;
import com.yelink.dfs.service.target.metrics.MetricsValuationCalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author idea
 */
@Service
@Slf4j
public class MetricsValuationCalServiceImpl extends ServiceImpl<MetricsValuationCalMapper, MetricsValuationCalEntity> implements MetricsValuationCalService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public boolean existTransactional(LambdaQueryWrapper<MetricsValuationCalEntity> wrapper) {
        return count(wrapper) > 0;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void removeTransactional(String workOrderNumber) {
        this.lambdaUpdate().eq(MetricsValuationCalEntity::getWorkOrderNumber, workOrderNumber).remove();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void batchSaveTransactional(List<MetricsValuationCalEntity> metricsValuationCalEntities) {
        this.saveBatch(metricsValuationCalEntities);
    }
}
