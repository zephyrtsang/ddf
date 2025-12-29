package com.yelink.dfs.service.impl.target;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.target.TargetThresholdTriggerTypeEnum;
import com.yelink.dfs.entity.target.TargetThresholdEntity;
import com.yelink.dfs.entity.target.dto.TargetInstanceDTO;
import com.yelink.dfs.entity.target.dto.UpdateTargetThresholdDTO;
import com.yelink.dfs.mapper.target.TargetThresholdMapper;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.target.TargetThresholdService;
import com.yelink.dfscommon.cache.RedisCache;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-05-24 12:14
 */
@Service
@AllArgsConstructor
public class TargetThresholdServiceImpl extends ServiceImpl<TargetThresholdMapper, TargetThresholdEntity> implements TargetThresholdService {

    private TargetThresholdMapper targetThresholdMapper;
    private ModelService modelService;
    private RedisTemplate redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateEntity(UpdateTargetThresholdDTO updateDTO) {
        List<TargetThresholdEntity> thresholdEntities = updateDTO.getThresholdEntities();
        if (CollectionUtils.isEmpty(thresholdEntities)) {
            return;
        }
        thresholdEntities = thresholdEntities.stream().filter(o -> o.getTriggerType() != null).toList();
        if (CollectionUtils.isEmpty(thresholdEntities)) {
            return;
        }
        /*if (triggerType == null) {
            throw new ResponseException("触发类型为空");
        }*/
        List<TargetThresholdEntity> notValid = thresholdEntities.stream().filter(o ->
                        o.getIsInstanceSetting().equals(Integer.valueOf(Constant.YES))
                                && o.getTriggerType() == TargetThresholdTriggerTypeEnum.CRAFT_PROCEDURE
                ).toList();
        // 按工艺工序参数判断的，不能再选具体实例
        if (!CollectionUtils.isEmpty(notValid)) {
            throw new ResponseException("按工艺工序时, 不能选择具体实例");
        }

        TargetThresholdEntity thresholdEntity = thresholdEntities.get(0);
        TargetThresholdTriggerTypeEnum triggerType = thresholdEntity.getTriggerType();
        // 删除原本绑定的信息
        LambdaQueryWrapper<TargetThresholdEntity> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(TargetThresholdEntity::getTargetName, thresholdEntity.getTargetName())
                .eq(TargetThresholdEntity::getTargetModelId, thresholdEntity.getTargetModelId())
                .eq(TargetThresholdEntity::getModelType, thresholdEntity.getModelType())
                .eq(TargetThresholdEntity::getModelId, thresholdEntity.getModelId());
        targetThresholdMapper.delete(deleteWrapper);
        // 统一设置指标阈值
        if (thresholdEntity.getIsInstanceSetting().equals(Integer.valueOf(Constant.NO))) {
            List<TargetInstanceDTO> instanceList = modelService.getTargetThresholdList(thresholdEntity.getModelType(),
                    thresholdEntity.getModelId(), thresholdEntity.getTargetModelId());
            List<TargetThresholdEntity> collect = instanceList.stream().map(targetInstanceDTO ->
                    TargetThresholdEntity.builder()
                            .id(null)
                            .instanceId(targetInstanceDTO.getInstanceId())
                            .modelType(thresholdEntity.getModelType())
                            .modelId(thresholdEntity.getModelId())
                            .referenceValue(thresholdEntity.getReferenceValue())
                            .lowerLimit(thresholdEntity.getLowerLimit())
                            .upperLimit(thresholdEntity.getUpperLimit())
                            .targetModelId(thresholdEntity.getTargetModelId())
                            .targetName(thresholdEntity.getTargetName())
                            .isInstanceSetting(Integer.parseInt(Constant.NO))
                            .alarmDefinitionCode(thresholdEntity.getAlarmDefinitionCode())
                            .triggerType(triggerType)
                            .extraInterfaceUrl(thresholdEntity.getExtraInterfaceUrl())
                            .remark(thresholdEntity.getRemark())
                            .build()).collect(Collectors.toList());
            this.saveBatch(collect);
        } else {
            // 按实例设置阈值
            thresholdEntities.forEach(o -> o.setId(null));
            this.saveBatch(thresholdEntities);
        }

        redisTemplate.delete(
                redisTemplate.keys(
                        RedisKeyPrefix.getModelThresholdKey(thresholdEntity.getModelId(), thresholdEntity.getTargetName(), "*")
                )
        );
    }

    @Override
    public double getLineReferenceValue(List<Integer> lineIds, String targetName) {
        LambdaQueryWrapper<TargetThresholdEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TargetThresholdEntity::getTargetName, targetName);
        if (!CollectionUtils.isEmpty(lineIds)) {
            queryWrapper.in(TargetThresholdEntity::getInstanceId, lineIds);
        }
        List<TargetThresholdEntity> thresholdEntities = this.list(queryWrapper);
        return thresholdEntities == null ? 0.0 : thresholdEntities.stream().mapToDouble(TargetThresholdEntity::getReferenceValue).sum();
    }

    @Override
    @RedisCache(timeUnit = TimeUnit.MINUTES, timeOut = 10)
    public TargetThresholdEntity getModelThreshold(Integer modelId, String targetName, Integer instanceId) {
        // 统一配置的, 不需要查实例
        TargetThresholdEntity baseThreshold = this.lambdaQuery()
                .eq(TargetThresholdEntity::getModelId, modelId)
                .eq(TargetThresholdEntity::getTargetName, targetName)
                .last("limit 1")
                .one();
        if (baseThreshold == null) {
            return null;
        }
        if (baseThreshold.getIsInstanceSetting().equals(Integer.parseInt(Constant.NO))) {
            return baseThreshold;
        }
        // 按照实例查
        return this.lambdaQuery()
                .eq(TargetThresholdEntity::getModelId, modelId)
                .eq(TargetThresholdEntity::getTargetName, targetName)
                .eq(TargetThresholdEntity::getInstanceId, instanceId)
                .last("limit 1")
                .one();
    }
}
