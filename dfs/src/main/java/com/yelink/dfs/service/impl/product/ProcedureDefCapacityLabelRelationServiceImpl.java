package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.model.CapacityLabelEntity;
import com.yelink.dfs.entity.product.ProcedureDefCapacityLabelRelationEntity;
import com.yelink.dfs.mapper.product.ProcedureDefCapacityLabelRelationMapper;
import com.yelink.dfs.service.model.CapacityLabelService;
import com.yelink.dfs.service.product.ProcedureDefCapacityLabelRelationService;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 工序定义和能力标签关联表Service实现类
 */
@Service
public class ProcedureDefCapacityLabelRelationServiceImpl extends ServiceImpl<ProcedureDefCapacityLabelRelationMapper, ProcedureDefCapacityLabelRelationEntity> implements ProcedureDefCapacityLabelRelationService {

    @Resource
    @Lazy
    private CapacityLabelService capacityLabelService;

    @Override
    public List<ProcedureDefCapacityLabelRelationEntity> getByProcedureDefCode(String procedureDefCode) {
        LambdaQueryWrapper<ProcedureDefCapacityLabelRelationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureDefCapacityLabelRelationEntity::getProcedureDefCode, procedureDefCode)
              .orderByAsc(ProcedureDefCapacityLabelRelationEntity::getPriority);
        List<ProcedureDefCapacityLabelRelationEntity> list = this.list(wrapper);
        for (ProcedureDefCapacityLabelRelationEntity entity : list) {
            CapacityLabelEntity labelCode = capacityLabelService.getByLabelCode(entity.getRelatedLabelCode());
            entity.setRelatedLabelName(labelCode.getLabelName());
        }
        return list;
    }

    @Override
    public List<ProcedureDefCapacityLabelRelationEntity> getByLabelCode(String labelCode) {
        LambdaQueryWrapper<ProcedureDefCapacityLabelRelationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureDefCapacityLabelRelationEntity::getRelatedLabelCode, labelCode)
              .orderByAsc(ProcedureDefCapacityLabelRelationEntity::getPriority);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchAdd(List<ProcedureDefCapacityLabelRelationEntity> entities) {
        return this.saveBatch(entities);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByProcedureDefCode(String procedureDefCode) {
        LambdaQueryWrapper<ProcedureDefCapacityLabelRelationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureDefCapacityLabelRelationEntity::getProcedureDefCode, procedureDefCode);
        return this.remove(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByLabelCode(String labelCode) {
        LambdaQueryWrapper<ProcedureDefCapacityLabelRelationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureDefCapacityLabelRelationEntity::getRelatedLabelCode, labelCode);
        return this.remove(wrapper);
    }
}