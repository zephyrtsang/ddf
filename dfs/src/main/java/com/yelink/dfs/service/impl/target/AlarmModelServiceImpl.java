package com.yelink.dfs.service.impl.target;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.AlarmModelEntity;
import com.yelink.dfs.mapper.target.AlarmModelMapper;
import com.yelink.dfs.service.target.AlarmModelService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-09-16 16:39
 */
@Service
@AllArgsConstructor
public class AlarmModelServiceImpl extends ServiceImpl<AlarmModelMapper, AlarmModelEntity> implements AlarmModelService {

    @Override
    public AlarmModelEntity getListByModelAndByAlarmDefinitionCode(Integer modelId, String alarmDefinitionCode) {
        LambdaQueryWrapper<AlarmModelEntity> alarmModelWrapper = new LambdaQueryWrapper<>();
        alarmModelWrapper.eq(AlarmModelEntity::getModelId, modelId)
                .eq(AlarmModelEntity::getAlarmDefinitionCode, alarmDefinitionCode);
        return this.getOne(alarmModelWrapper);
    }

    @Override
    public List<AlarmModelEntity> getListByModelIds(List<Integer> modelIds) {
        if (CollectionUtils.isEmpty(modelIds)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<AlarmModelEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AlarmModelEntity::getModelId, modelIds);
        return this.list(wrapper);
    }

    @Override
    public void removeByModelId(Integer modelId) {
        LambdaQueryWrapper<AlarmModelEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlarmModelEntity::getModelId, modelId);
        this.remove(wrapper);
    }
}
