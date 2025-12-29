package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureProcessParameterEntity;
import com.yelink.dfs.mapper.product.CraftProcedureMapper;
import com.yelink.dfs.mapper.product.ProcedureMapper;
import com.yelink.dfs.mapper.product.ProcedureProcessParameterMapper;
import com.yelink.dfs.service.product.ProcedureProcessParameterService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * Service
 *
 * @author Chensn
 * @Date 2021-03-24 10:40
 */
@Service
public class ProcedureProcessParameterServiceImpl extends ServiceImpl<ProcedureProcessParameterMapper, ProcedureProcessParameterEntity> implements ProcedureProcessParameterService {

    @Resource
    private CraftProcedureMapper craftProcedureMapper;
    @Resource
    private ProcedureMapper procedureMapper;

    @Override
    public List<ProcedureProcessParameterEntity> getListByProcedureCode(Integer procedureId) {
        List<ProcedureProcessParameterEntity> list = new ArrayList<>();
        //CraftProcedureEntity craftProcedureEntity = craftProcedureMapper.selectById(craftProcedureId);
        //if (craftProcedureEntity == null) {
        //    return list;
        //}
        ProcedureEntity procedureEntity = procedureMapper.selectById(procedureId);
        if (procedureEntity == null) {
            return list;
        }
        LambdaQueryWrapper<ProcedureProcessParameterEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProcedureProcessParameterEntity::getProcedureCode, procedureEntity.getProcedureCode());
        return this.list(queryWrapper);
    }
}
