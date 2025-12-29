package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.common.VersionChangeCraftProcedureDTO;
import com.yelink.dfs.entity.product.ProcedureDeviceTypeEntity;
import com.yelink.dfs.mapper.product.CraftProcedureMapper;
import com.yelink.dfs.mapper.product.ProcedureDeviceTypeMapper;
import com.yelink.dfs.open.v1.craft.vo.ProcedureDeviceSelectDTO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.common.VersionChangeRecordService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.ProcedureDeviceTypeService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-05-25 16:37
 */
@Service
public class ProcedureDeviceTypeServiceImpl extends ServiceImpl<ProcedureDeviceTypeMapper, ProcedureDeviceTypeEntity> implements ProcedureDeviceTypeService {

    @Resource
    private FastDfsClientService fastDfsClientService;
    @Resource
    private CraftService craftService;
    @Resource
    private CraftProcedureMapper craftProcedureMapper;
    @Resource
    private ProcedureDeviceTypeMapper procedureDeviceTypeMapper;
    @Resource
    private VersionChangeRecordService versionChangeRecordService;

    @Override
    public Map<Integer, Double> getAllDeviceSpeedInCraft(Integer craftId) {
        LambdaQueryWrapper<ProcedureDeviceTypeEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(ProcedureDeviceTypeEntity::getCraftId, craftId)
                .isNotNull(ProcedureDeviceTypeEntity::getTheoreticalSpeed);
        List<ProcedureDeviceTypeEntity> typeEntities = this.list(lambda);
        return typeEntities.stream().collect(Collectors.toMap(
                ProcedureDeviceTypeEntity::getDeviceModelId,
                ProcedureDeviceTypeEntity::getTheoreticalSpeed,
                (o1, o2) -> o1 < o2 ? o1 : o2));
    }

    @Override
    public void updateEntityById(ProcedureDeviceTypeEntity deviceTypeEntity) {
        // 删除fastDfs的附件
//        try {
//            if (deviceTypeEntity.getFormulaFileUrl() != null) {
//                fastDfsClientService.deleteFile(deviceTypeEntity.getFormulaFileUrl());
//            }
//        } catch (Exception e) {
//            log.error("", e);
//        }
        // 同个设备类型，配方号不能相同（包括配方为空的数据）
//        Long count = this.lambdaQuery()
//                .ne(ProcedureDeviceTypeEntity::getId, deviceTypeEntity.getId())
//                .eq(ProcedureDeviceTypeEntity::getCraftId, deviceTypeEntity.getCraftId())
//                .eq(ProcedureDeviceTypeEntity::getProcedureId, deviceTypeEntity.getProcedureId())
//                .eq(ProcedureDeviceTypeEntity::getDeviceModelId, deviceTypeEntity.getDeviceModelId())
//                .eq(ProcedureDeviceTypeEntity::getFormulaNum, deviceTypeEntity.getFormulaNum())
//                .count();
//        if (count > 0) {
//            throw new ResponseException(RespCodeEnum.EXIST_SAME_FORMULA_NUMBER);
//        }
        if (deviceTypeEntity.getTheoreticalSpeed() != null) {
            LambdaUpdateWrapper<ProcedureDeviceTypeEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(ProcedureDeviceTypeEntity::getCraftId, deviceTypeEntity.getCraftId())
                    .eq(ProcedureDeviceTypeEntity::getProcedureId, deviceTypeEntity.getProcedureId())
                    .set(ProcedureDeviceTypeEntity::getTheoreticalSpeed, deviceTypeEntity.getTheoreticalSpeed())
                    .set(ProcedureDeviceTypeEntity::getUnit, deviceTypeEntity.getUnit());
            this.update(uw);
        }
        versionChangeRecordService.changeVersionCraftProcedure(VersionChangeCraftProcedureDTO.builder()
                .description("设备 - 更新")
                .craftProcedureId(deviceTypeEntity.getProcedureId())
                .build()
        );
        this.updateById(deviceTypeEntity);
    }

    @Override
    public void deleteEntityById(ProcedureDeviceTypeEntity entity) {
        // 删除fastDfs的附件
//        try {
//            if (entity.getFormulaFileUrl() != null) {
//                fastDfsClientService.deleteFile(entity.getFormulaFileUrl());
//            }
//        } catch (Exception e) {
//            log.error("", e);
//        }
        this.removeById(entity.getId());
    }

    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    @Override
    public Boolean addTargetReference(ProcedureDeviceTypeEntity deviceTypeEntity) {
        // 同个设备类型，配方号不能相同（包括配方为空的数据）
//        Long count = this.lambdaQuery().eq(ProcedureDeviceTypeEntity::getCraftId, deviceTypeEntity.getCraftId())
//                .eq(ProcedureDeviceTypeEntity::getProcedureId, deviceTypeEntity.getProcedureId())
//                .eq(ProcedureDeviceTypeEntity::getDeviceModelId, deviceTypeEntity.getDeviceModelId())
//                .eq(ProcedureDeviceTypeEntity::getFormulaNum, deviceTypeEntity.getFormulaNum())
//                .count();
//        if (count > 0) {
//            throw new ResponseException(RespCodeEnum.EXIST_SAME_FORMULA_NUMBER);
//        }
        deviceTypeEntity.setCraftCode(craftService.getById(deviceTypeEntity.getCraftId()).getCraftCode());
        deviceTypeEntity.setProcedureName(craftProcedureMapper.selectById(deviceTypeEntity.getProcedureId()).getProcedureName());
        versionChangeRecordService.changeVersionCraftProcedure(VersionChangeCraftProcedureDTO.builder()
                .description("设备 - 新增")
                .craftProcedureId(deviceTypeEntity.getProcedureId())
                .build()
        );
        return this.save(deviceTypeEntity);
    }

    @Override
    public ProcedureDeviceTypeEntity getProcedureId(Integer craftId, Integer modelId) {
        QueryWrapper<ProcedureDeviceTypeEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(ProcedureDeviceTypeEntity::getCraftId, craftId)
                .eq(ProcedureDeviceTypeEntity::getDeviceModelId, modelId);
        return procedureDeviceTypeMapper.selectOne(wrapper);
    }


    @Override
    public Page<ProcedureDeviceTypeEntity> getList(ProcedureDeviceSelectDTO selectDTO) {
        LambdaQueryWrapper<ProcedureDeviceTypeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureDeviceTypeEntity::getProcedureId, selectDTO.getCraftProcedureId())
                .like(StringUtils.isNotBlank(selectDTO.getDeviceTypeName()), ProcedureDeviceTypeEntity::getDeviceTypeName, selectDTO.getDeviceTypeName())
        ;
        return this.page(selectDTO.sortPage(), wrapper);
    }

    @Override
    public void addProcedureDeviceType(List<ProcedureDeviceTypeEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        this.lambdaUpdate()
                .eq(ProcedureDeviceTypeEntity::getCraftId, list.get(0).getCraftId())
                .eq(ProcedureDeviceTypeEntity::getProcedureId, list.get(0).getProcedureId())
                .remove();
        for (ProcedureDeviceTypeEntity deviceType : list) {
            deviceType.setCraftCode(craftService.getById(deviceType.getCraftId()).getCraftCode());
            deviceType.setProcedureName(craftProcedureMapper.selectById(deviceType.getProcedureId()).getProcedureName());
            versionChangeRecordService.changeVersionCraftProcedure(VersionChangeCraftProcedureDTO.builder()
                    .description("设备 - 新增/更新")
                    .craftProcedureId(deviceType.getProcedureId())
                    .build()
            );
        }
        this.saveOrUpdateBatch(list);
    }

}
