package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.ProcedureMaterialEntity;
import com.yelink.dfs.mapper.product.ProcedureMaterialMapper;
import com.yelink.dfs.open.v1.craft.vo.ProcedureMaterialSelectDTO;
import com.yelink.dfs.service.product.ProcedureMaterialService;
import com.yelink.dfscommon.constant.ResponseException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-05-25 21:18
 */
@Service
public class ProcedureMaterialServiceImpl extends ServiceImpl<ProcedureMaterialMapper, ProcedureMaterialEntity> implements ProcedureMaterialService {

    @Override
    public void removeByCraftId(Integer craftId) {
        LambdaQueryWrapper<ProcedureMaterialEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureMaterialEntity::getCraftId, craftId);
        this.remove(wrapper);
    }

    @Override
    public Page<ProcedureMaterialEntity> getList(ProcedureMaterialSelectDTO selectDTO) {
        LambdaQueryWrapper<ProcedureMaterialEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureMaterialEntity::getProcedureId, selectDTO.getCraftProcedureId())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialCode()), ProcedureMaterialEntity::getMaterialCode, selectDTO.getMaterialCode())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialName()), ProcedureMaterialEntity::getMaterialName, selectDTO.getMaterialName())
        ;
        return this.page(selectDTO.sortPage(), wrapper);
    }

    @Override
    public void saveEntity(ProcedureMaterialEntity procedureMaterialEntity) {
        // 同个工序下只能新增一个工序物料
        Long count = this.lambdaQuery().eq(ProcedureMaterialEntity::getCraftId, procedureMaterialEntity.getCraftId())
                .eq(ProcedureMaterialEntity::getProcedureId, procedureMaterialEntity.getProcedureId())
                .count();
        if (count > 0) {
            throw new ResponseException("该工序下只能新增一个工序物料");
        }
        this.save(procedureMaterialEntity);
    }
}
