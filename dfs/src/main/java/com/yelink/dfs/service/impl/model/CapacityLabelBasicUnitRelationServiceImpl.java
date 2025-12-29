package com.yelink.dfs.service.impl.model;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.model.CapacityLabelBasicUnitRelationEntity;
import com.yelink.dfs.mapper.model.CapacityLabelBasicUnitRelationMapper;
import com.yelink.dfs.service.model.CapacityLabelBasicUnitRelationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 能力标签关联的生产基本单元Service实现类
 */
@Service
public class CapacityLabelBasicUnitRelationServiceImpl extends ServiceImpl<CapacityLabelBasicUnitRelationMapper, CapacityLabelBasicUnitRelationEntity> implements CapacityLabelBasicUnitRelationService {

    @Override
    public List<CapacityLabelBasicUnitRelationEntity> getByLabelCode(String labelCode) {
        LambdaQueryWrapper<CapacityLabelBasicUnitRelationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CapacityLabelBasicUnitRelationEntity::getLabelCode, labelCode);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchAdd(List<CapacityLabelBasicUnitRelationEntity> entities) {
        return this.saveBatch(entities);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByLabelCode(String labelCode) {
        LambdaQueryWrapper<CapacityLabelBasicUnitRelationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CapacityLabelBasicUnitRelationEntity::getLabelCode, labelCode);
        return this.remove(wrapper);
    }

    @Override
    public List<CapacityLabelBasicUnitRelationEntity> getByBasicUnit(String type, Integer id) {
        LambdaQueryWrapper<CapacityLabelBasicUnitRelationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CapacityLabelBasicUnitRelationEntity::getProductionBasicUnitType, type)
              .eq(CapacityLabelBasicUnitRelationEntity::getProductionBasicUnitId, id);
        return this.list(wrapper);
    }
}