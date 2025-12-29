package com.yelink.dfs.service.impl.defect;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.defect.MaintainFaultTypeDefineEntity;
import com.yelink.dfs.entity.defect.MaintainSchemeFaultEntity;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.maintain.MaintainSchemeEntity;
import com.yelink.dfs.mapper.defect.MaintainSchemeFaultMapper;
import com.yelink.dfs.service.defect.MaintainFaultTypeDefineService;
import com.yelink.dfs.service.defect.MaintainSchemeFaultService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 质检方案和故障类型定义实现类
 * @Author: SQ
 * @Date: 2022/4/19 17:52
 * @Version:1.0
 */
@Service
@Slf4j
public class MaintainSchemeFaultServiceImpl extends ServiceImpl<MaintainSchemeFaultMapper, MaintainSchemeFaultEntity> implements MaintainSchemeFaultService {

    @Autowired
    private MaintainFaultTypeDefineService maintainFaultTypeDefineService;

    @Override
    public List<MaintainSchemeFaultEntity> getById(Integer faultTypeId) {
        QueryWrapper<MaintainSchemeFaultEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MaintainSchemeFaultEntity::getMaintainFaultTypeId, faultTypeId);
        List<MaintainSchemeFaultEntity> list = this.list(queryWrapper);
        return list;
    }

    @Override
    public void saveSchemeFault(MaintainSchemeEntity entity) {
        List<TypeEnumDTO> faultTypes = entity.getFaultTypes();
        // 获取故障类型集合
        for (TypeEnumDTO faultType : faultTypes) {
            QueryWrapper<MaintainFaultTypeDefineEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(MaintainFaultTypeDefineEntity::getMaintainFaultCode, faultType.getCode());
            MaintainFaultTypeDefineEntity defineServiceOne = maintainFaultTypeDefineService.getOne(queryWrapper);
            MaintainSchemeFaultEntity maintainSchemeEntity = MaintainSchemeFaultEntity.builder()
                    .maintainFaultTypeId(defineServiceOne.getId())
                    .maintainSchemeId(entity.getSchemeId())
                    .build();
            this.save(maintainSchemeEntity);
        }
    }

    @Override
    public void deleteBySchemeFault(Integer schemeId) {
        QueryWrapper<MaintainSchemeFaultEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MaintainSchemeFaultEntity::getMaintainSchemeId, schemeId);
        this.remove(queryWrapper);
    }
}
