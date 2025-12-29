package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.ProcedureInspectRecordBaseUnitRelationEntity;
import com.yelink.dfs.mapper.product.ProcedureInspectRecordBaseUnitRelationMapper;
import com.yelink.dfs.service.product.ProcedureInspectRecordBaseUnitRelationService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 工序基本单元关联表 服务实现类
 *
 * @author assistant
 * @Date 2024-03-13
 */
@Service
public class ProcedureInspectRecordInspectRecordBaseUnitRelationRelationServiceImpl extends ServiceImpl<ProcedureInspectRecordBaseUnitRelationMapper, ProcedureInspectRecordBaseUnitRelationEntity> implements ProcedureInspectRecordBaseUnitRelationService {

    @Override
    public List<ProcedureInspectRecordBaseUnitRelationEntity> getByProcedureInspectRecordId(Integer procedureInspectRecordId) {
        LambdaQueryWrapper<ProcedureInspectRecordBaseUnitRelationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureInspectRecordBaseUnitRelationEntity::getProcedureInspectRecordId, procedureInspectRecordId);
        return this.list(wrapper);
    }

}