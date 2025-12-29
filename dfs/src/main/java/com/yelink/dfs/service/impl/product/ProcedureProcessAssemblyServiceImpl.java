package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.ProcedureProcessAssemblyEntity;
import com.yelink.dfs.mapper.product.ProcedureProcessAssemblyMapper;
import com.yelink.dfs.open.v1.craft.vo.ProcedureProcessAssemblySelectDTO;
import com.yelink.dfs.service.product.ProcedureProcessAssemblyService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-05-25 21:18
 */
@Service
public class ProcedureProcessAssemblyServiceImpl extends ServiceImpl<ProcedureProcessAssemblyMapper, ProcedureProcessAssemblyEntity> implements ProcedureProcessAssemblyService {

    private  ProcedureProcessAssemblyMapper procedureProcessAssemblyMapper;

    /**
     * 根据工序id获取工序工装
     * @return
     */
    @Override
    public List<ProcedureProcessAssemblyEntity> getListById(Integer id) {
        LambdaQueryWrapper<ProcedureProcessAssemblyEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureProcessAssemblyEntity::getProcedureId, id);
        List<ProcedureProcessAssemblyEntity> list = this.list(wrapper);
        return list;
    }

    /**
     * 根据工序id删除对应工序工装信息
     *
     * @return
     */
    @Override
    public boolean deleteByProcedureId(Integer id) {
        LambdaQueryWrapper<ProcedureProcessAssemblyEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureProcessAssemblyEntity::getProcedureId, id);
        return this.remove(wrapper);
    }

    @Override
    public Boolean saveEntity(ProcedureProcessAssemblyEntity entity) {
        LambdaQueryWrapper<ProcedureProcessAssemblyEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureProcessAssemblyEntity::getProcedureId, entity.getProcedureId());
        wrapper.eq(ProcedureProcessAssemblyEntity::getProcessAssemblyCode, entity.getProcessAssemblyCode());
        if (this.count(wrapper) > 0) {
            throw new ResponseException(RespCodeEnum.PROCEDURE_PROCESS_ASSEMBLY_IS_EXIST);
        }
        return  this.save(entity);
    }

    @Override
    public Page<ProcedureProcessAssemblyEntity> getList(ProcedureProcessAssemblySelectDTO selectDTO) {
        LambdaQueryWrapper<ProcedureProcessAssemblyEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureProcessAssemblyEntity::getProcedureId, selectDTO.getCraftProcedureId())
                .like(StringUtils.isNotBlank(selectDTO.getProcessAssemblyCode()), ProcedureProcessAssemblyEntity::getProcessAssemblyCode, selectDTO.getProcessAssemblyCode())
                .like(StringUtils.isNotBlank(selectDTO.getProcessAssemblyName()), ProcedureProcessAssemblyEntity::getProcessAssemblyName, selectDTO.getProcessAssemblyName())
        ;
        return this.page(selectDTO.sortPage(), wrapper);
    }
}
