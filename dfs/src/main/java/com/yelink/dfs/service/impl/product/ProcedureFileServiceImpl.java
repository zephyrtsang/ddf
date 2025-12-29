package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.AppendixTypeEnum;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureFileEntity;
import com.yelink.dfs.mapper.product.ProcedureFileMapper;
import com.yelink.dfs.open.v1.craft.vo.ProcedureFileSelectDTO;
import com.yelink.dfs.open.v2.common.dto.AppendixDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftAppendixDTO;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.ProcedureFileService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
@Service
public class ProcedureFileServiceImpl extends ServiceImpl<ProcedureFileMapper, ProcedureFileEntity> implements ProcedureFileService {

    @Lazy
    @Resource
    private CraftService craftService;
    @Lazy
    @Resource
    private CraftProcedureService craftProcedureService;

    @Override
    public List<ProcedureFileEntity> getEntityByProcedureIdAndCraftId(Integer craftProcedureId) {
        LambdaQueryWrapper<ProcedureFileEntity> procedureFileWrapper = new LambdaQueryWrapper<>();
        procedureFileWrapper.eq(ProcedureFileEntity::getProcedureId,craftProcedureId);
        return this.list(procedureFileWrapper);
    }

    @Override
    public Page<ProcedureFileEntity> getList(ProcedureFileSelectDTO selectDTO) {
        LambdaQueryWrapper<ProcedureFileEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureFileEntity::getProcedureId, selectDTO.getCraftProcedureId())
                .like(StringUtils.isNotBlank(selectDTO.getFileName()), ProcedureFileEntity::getName, selectDTO.getFileName())
        ;
        return this.page(selectDTO.sortPage(), wrapper);
    }

    @Override
    public List<AppendixDTO> getList(CraftAppendixDTO dto) {
        List<AppendixDTO> appendixList = new ArrayList<>();
        CraftEntity craftEntity = craftService.getCraft(dto.getCraftCode(), dto.getIsTemplate());
        if (craftEntity == null) {
            return appendixList;
        }
        LambdaQueryChainWrapper<ProcedureFileEntity> wrapper = this.lambdaQuery().eq(ProcedureFileEntity::getCraftId, craftEntity.getCraftId());
        if(StringUtils.isNotBlank(dto.getFacType())) {
            List<CraftProcedureEntity> craftProcedures = craftProcedureService.lambdaQuery()
                    .eq(CraftProcedureEntity::getCraftId, craftEntity.getCraftId())
                    .eq(CraftProcedureEntity::getFacType, dto.getFacType())
                    .list();
            if(craftProcedures.isEmpty()) {
                return appendixList;
            }
            List<Integer> craftProcedureIds = craftProcedures.stream().map(CraftProcedureEntity::getId).collect(Collectors.toList());
            wrapper.in(ProcedureFileEntity::getProcedureId, craftProcedureIds);
        }
        List<ProcedureFileEntity> list = wrapper.list();
        for (ProcedureFileEntity entity : list) {
            AppendixDTO build = AppendixDTO.builder().fileName(entity.getName())
                    .filePath(entity.getFileUrl())
                    .relateId(String.valueOf(entity.getProcedureId()))
                    .type(AppendixTypeEnum.PROCEDURE_APPENDIX.getCode())
                    .build();
            appendixList.add(build);
        }
        return appendixList;
    }
}
