package com.yelink.dfs.service.impl.target.metrics.method.increase;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.product.BomStateEnum;
import com.yelink.dfs.constant.product.CraftStateEnum;
import com.yelink.dfs.constant.product.MaterialStateEnum;
import com.yelink.dfs.constant.product.ProcedureStateEnum;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsIncreaseBaseWeeklyEntity;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ProcedureService;
import com.yelink.dfs.service.target.metrics.MetricsIncreaseBaseWeeklyService;
import com.yelink.dfscommon.constant.dfs.ModuleEnum;
import com.yelink.metrics.api.time.WeeklyVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * 增长基础数据-每周统计
 * @author idea
 */
@Slf4j
@Service("increaseBaseWeekly")
public class IncreaseBaseWeeklyImpl extends AbstractMethodServiceImpl {
    @Resource
    private MaterialService materialService;
    @Resource
    private BomService bomService;
    @Resource
    private CraftService craftService;
    @Resource
    private ProcedureService procedureService;
    @Resource
    private MetricsIncreaseBaseWeeklyService metricsIncreaseBaseWeeklyService;

    @Override
    public void deal(TargetModelEntity entity) {
        WeeklyVO weeklyVO = getWeeklyVO();
        Date startTime = weeklyVO.getStartTime();
        Date endTime = weeklyVO.getEndTime();
        int materialIncreaseCount = materialService.lambdaQuery()
                .ge(MaterialEntity::getReleaseTime, startTime)
                .le(MaterialEntity::getReleaseTime, endTime)
                .or(o-> o
                        .ge(MaterialEntity::getCreateTime, startTime)
                        .le(MaterialEntity::getCreateTime, endTime)
                        .eq(MaterialEntity::getState, MaterialStateEnum.RELEASE.getCode())
                )
                .count().intValue();
        int bomIncreaseCount = bomService.lambdaQuery()
                .ge(BomEntity::getReleaseTime, startTime)
                .le(BomEntity::getReleaseTime, endTime)
                .or(o-> o
                        .ge(BomEntity::getCreateTime, startTime)
                        .le(BomEntity::getCreateTime, endTime)
                        .eq(BomEntity::getState, BomStateEnum.RELEASED.getCode())
                )
                .count().intValue();
        int craftIncreaseCount = craftService.lambdaQuery()
                .ge(CraftEntity::getReleaseTime, startTime)
                .le(CraftEntity::getReleaseTime, endTime)
                .or(o-> o
                        .ge(CraftEntity::getCreateTime, startTime)
                        .le(CraftEntity::getCreateTime, endTime)
                        .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                )
                .count().intValue();
        int procedureIncreaseCount = procedureService.lambdaQuery()
                .ge(ProcedureEntity::getReleaseTime, startTime)
                .le(ProcedureEntity::getReleaseTime, endTime)
                .or(o-> o
                        .ge(ProcedureEntity::getCreateTime, startTime)
                        .le(ProcedureEntity::getCreateTime, endTime)
                        .eq(ProcedureEntity::getState, ProcedureStateEnum.RELEASED.getCode())
                )
                .count().intValue();
        Date now = new Date();
        List<MetricsIncreaseBaseWeeklyEntity> results = Stream.of(
                MetricsIncreaseBaseWeeklyEntity.builder().category(ModuleEnum.MATERIAL.getCode()).releaseIncreaseCount(materialIncreaseCount).build(),
                MetricsIncreaseBaseWeeklyEntity.builder().category(ModuleEnum.BOM.getCode()).releaseIncreaseCount(bomIncreaseCount).build(),
                MetricsIncreaseBaseWeeklyEntity.builder().category(ModuleEnum.CRAFT.getCode()).releaseIncreaseCount(craftIncreaseCount).build(),
                MetricsIncreaseBaseWeeklyEntity.builder().category(ModuleEnum.PROCEDURE.getCode()).releaseIncreaseCount(procedureIncreaseCount).build()
        ).peek(e -> {
            // 本周第一天
            e.setRecordTime(weeklyVO.getRecordTime());
            // 今年第几周
            e.setWeekOfYear(weeklyVO.getWeekOfYear());
            e.setTime(now);
        }).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(results)) {
            metricsIncreaseBaseWeeklyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

}
