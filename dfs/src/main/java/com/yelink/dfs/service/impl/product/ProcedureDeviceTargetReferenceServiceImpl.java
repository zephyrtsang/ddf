package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.ProcedureDeviceTargetReferenceEntity;
import com.yelink.dfs.mapper.product.ProcedureDeviceTargetReferenceMapper;
import com.yelink.dfs.service.product.ProcedureDeviceTargetReferenceService;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-06-17 14:32
 */
@Service
@AllArgsConstructor
public class ProcedureDeviceTargetReferenceServiceImpl extends ServiceImpl<ProcedureDeviceTargetReferenceMapper, ProcedureDeviceTargetReferenceEntity> implements ProcedureDeviceTargetReferenceService {
    private ProcedureDeviceTargetReferenceMapper referenceMapper;

    @Override
    public ProcedureDeviceTargetReferenceEntity getReferenceValue(Integer craftId, Integer procedureId, Integer modelId, String targetName) {
        QueryWrapper<ProcedureDeviceTargetReferenceEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(ProcedureDeviceTargetReferenceEntity::getCraftId, craftId)
                .eq(ProcedureDeviceTargetReferenceEntity::getProcedureId, procedureId)
                .eq(ProcedureDeviceTargetReferenceEntity::getTargetName, targetName)
                .eq(ProcedureDeviceTargetReferenceEntity::getDeviceModelId, modelId);
        return referenceMapper.selectOne(wrapper);


    }

    @Override
    public ProcedureDeviceTargetReferenceEntity getReferenceValueByMoreBatch(Integer modelId, String targetName) {
        QueryWrapper<ProcedureDeviceTargetReferenceEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(ProcedureDeviceTargetReferenceEntity::getTargetName, targetName)
                .eq(ProcedureDeviceTargetReferenceEntity::getDeviceModelId, modelId)
                .last("limit 1");
        return referenceMapper.selectOne(wrapper);
    }

    @Override
    public List<ProcedureDeviceTargetReferenceEntity> getProcessEquipmentParameters(Integer craftId, Integer procedureId, Integer deviceModelId) {
        LambdaQueryWrapper<ProcedureDeviceTargetReferenceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(craftId != null, ProcedureDeviceTargetReferenceEntity::getCraftId, craftId);
        wrapper.eq(procedureId != null, ProcedureDeviceTargetReferenceEntity::getProcedureId, procedureId);
        wrapper.eq(deviceModelId != null, ProcedureDeviceTargetReferenceEntity::getDeviceModelId, deviceModelId);
        return referenceMapper.selectList(wrapper);
    }
}
