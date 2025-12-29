package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.statement.dto.WorkOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByCenterMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByUnitMaterialVO;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsWorkOrderMapper;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
public class MetricsWorkOrderServiceImpl extends ServiceImpl<MetricsWorkOrderMapper, MetricsWorkOrderEntity> implements MetricsWorkOrderService {

    @Resource
    private MetricsWorkOrderMapper metricsWorkOrderMapper;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsWorkOrderEntity> results) {
        // 找出之前存在的，赋值 id 并批量更新
        List<MetricsWorkOrderEntity> exitRecord = list(Wrappers.lambdaQuery(MetricsWorkOrderEntity.class)
                .in(MetricsWorkOrderEntity::getWorkOrderNumber, results.stream().map(MetricsWorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList()))
        );
        Map<String, Integer> numberIdMap = exitRecord.stream().collect(Collectors.toMap(MetricsWorkOrderEntity::getWorkOrderNumber, MetricsWorkOrderEntity::getId));
        results.forEach(e -> {
            String orderNumber = e.getWorkOrderNumber();
            if(numberIdMap.containsKey(orderNumber)) {
                e.setId(numberIdMap.get(orderNumber));
            }
        });
        saveOrUpdateBatch(results);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void batchSaveTransactional(List<MetricsWorkOrderEntity> recordWorkOrderStateEntities) {
        // this.saveOrUpdateBatch(recordWorkOrderStateEntities);
        for(MetricsWorkOrderEntity item : recordWorkOrderStateEntities)
        {
            MetricsWorkOrderEntity workOrderEntity =  metricsWorkOrderMapper.selectOne(new LambdaQueryWrapper<MetricsWorkOrderEntity>().eq(MetricsWorkOrderEntity::getId, item.getId()).last("for update"));
            if (!ObjectUtils.isEmpty(workOrderEntity)) {
                metricsWorkOrderMapper.updateById(item);
                continue;
            }
            metricsWorkOrderMapper.insert(item);
        }
     }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void removeTransactional(String workOrderNumber) {
        this.lambdaUpdate().eq(MetricsWorkOrderEntity::getWorkOrderNumber, workOrderNumber).remove();
    }

    @Override
    public void setInitWorkOrder() {
    }

}
