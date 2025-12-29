package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceStateDailyEntity;
import com.yelink.dfs.entity.target.metrics.dto.DeviceStateFaultDailyDTO;
import com.yelink.dfs.mapper.target.metrics.MetricsDeviceStateDailyMapper;
import com.yelink.dfs.open.v1.metrics.dto.DeviceStateDailySelectDTO;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.target.metrics.MetricsDeviceStateDailyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-13 16:24
 */
@Service
public class MetricsDeviceStateDailyServiceImpl extends ServiceImpl<MetricsDeviceStateDailyMapper, MetricsDeviceStateDailyEntity> implements MetricsDeviceStateDailyService {

    @Autowired
    DeviceService deviceService;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateDaily(MetricsDeviceStateDailyEntity entity) {
        MetricsDeviceStateDailyEntity one = this.lambdaQuery()
                .select(MetricsDeviceStateDailyEntity::getId)
                .eq(MetricsDeviceStateDailyEntity::getRecordDate, entity.getRecordDate())
                .eq(MetricsDeviceStateDailyEntity::getDeviceId, entity.getDeviceId()).one();
        if (one == null) {
            this.save(entity);
        } else {
            entity.setId(one.getId());
            this.updateById(entity);
        }
    }

    @Override
    public void saveOrUpdateDailyFault(DeviceStateFaultDailyDTO dto) {
        MetricsDeviceStateDailyEntity one = this.lambdaQuery()
                .eq(MetricsDeviceStateDailyEntity::getRecordDate, dto.getRecordDate())
                .eq(MetricsDeviceStateDailyEntity::getDeviceId, dto.getDeviceId()).one();

        if (one == null) {
            one = MetricsDeviceStateDailyEntity.builder()
                    .deviceId(dto.getDeviceId())
                    .recordDate(dto.getRecordDate())
                    .stop(0)
                    .pause(0)
                    .running(0)
                    .faultQuantity(0)
                    .build();
        }
        if (dto.getDeltaFault() != null) {
            one.setFaultQuantity(one.getFaultQuantity() + dto.getDeltaFault());
        }
        this.saveOrUpdate(one);

    }

    @Override
    public Page<MetricsDeviceStateDailyEntity> getPage(DeviceStateDailySelectDTO dto) {
        Page<MetricsDeviceStateDailyEntity> page = dto.sortAndLimitPage(MetricsDeviceStateDailyEntity.class);
        return this.lambdaQuery()
                .eq(dto.getDeviceId() != null, MetricsDeviceStateDailyEntity::getDeviceId, dto.getDeviceId())
                .eq(MetricsDeviceStateDailyEntity::getRecordDate, dto.getRecordDate())
                .page(page);

    }

}
