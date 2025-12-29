package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.ProcedureMaterialUsedEntity;
import com.yelink.dfs.mapper.product.ProcedureMaterialUsedMapper;
import com.yelink.dfs.open.v1.craft.vo.ProcedureMaterialSelectDTO;
import com.yelink.dfs.service.product.ProcedureMaterialUsedService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-05-25 21:18
 */
@Service
public class ProcedureMaterialUsedServiceImpl extends ServiceImpl<ProcedureMaterialUsedMapper, ProcedureMaterialUsedEntity> implements ProcedureMaterialUsedService {

    @Override
    public void removeByCraftId(Integer craftId) {
        LambdaQueryWrapper<ProcedureMaterialUsedEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureMaterialUsedEntity::getCraftId, craftId);
        this.remove(wrapper);
    }

    @Override
    public Page<ProcedureMaterialUsedEntity> getList(ProcedureMaterialSelectDTO selectDTO) {
        LambdaQueryWrapper<ProcedureMaterialUsedEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureMaterialUsedEntity::getProcedureId, selectDTO.getCraftProcedureId())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialCode()), ProcedureMaterialUsedEntity::getMaterialCode, selectDTO.getMaterialCode())
                .like(StringUtils.isNotBlank(selectDTO.getMaterialName()), ProcedureMaterialUsedEntity::getMaterialName, selectDTO.getMaterialName())
        ;
        return this.page(selectDTO.sortPage(), wrapper);
    }
}
