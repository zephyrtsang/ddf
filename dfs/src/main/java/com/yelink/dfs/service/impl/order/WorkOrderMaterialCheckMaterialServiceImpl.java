package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.product.BomItemTypeEnum;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderMaterialCheckMaterialEntity;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureMaterialEntity;
import com.yelink.dfs.entity.product.ProcedureMaterialUsedEntity;
import com.yelink.dfs.entity.product.ReplaceSchemeEntity;
import com.yelink.dfs.entity.product.ReplaceSchemeMaterialEntity;
import com.yelink.dfs.entity.product.dto.ReplaceSchemeSelectDTO;
import com.yelink.dfs.mapper.order.WorkOrderMapper;
import com.yelink.dfs.mapper.order.WorkOrderMaterialCheckMaterialMapper;
import com.yelink.dfs.mapper.product.CraftProcedureMapper;
import com.yelink.dfs.service.order.WorkOrderMaterialCheckMaterialService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ProcedureMaterialService;
import com.yelink.dfs.service.product.ProcedureMaterialUsedService;
import com.yelink.dfs.service.product.ReplaceSchemeService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ams.ShowTypeEnum;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-03-11 10:18
 */
@Service
@Slf4j
public class WorkOrderMaterialCheckMaterialServiceImpl extends ServiceImpl<WorkOrderMaterialCheckMaterialMapper, WorkOrderMaterialCheckMaterialEntity> implements WorkOrderMaterialCheckMaterialService {
    @Resource
    private WorkOrderMapper workOrderMapper;
    @Resource
    private MaterialService materialService;
    @Resource
    private ProcedureMaterialUsedService procedureMaterialUsedService;
    @Resource
    private CraftProcedureMapper craftProcedureMapper;
    @Resource
    @Lazy
    private BomService bomService;
    @Resource
    private ReplaceSchemeService replaceSchemeService;
    @Override
    public List<WorkOrderMaterialCheckMaterialEntity> add(WorkOrderEntity workOrderEntity) {
        String workOrderNumber = workOrderEntity.getWorkOrderNumber();
        // 查询最新的bom
        BomEntity bomEntity = bomService.getLatestBomByCode(workOrderEntity.getMaterialCode(), workOrderEntity.getSkuId());
        if (bomEntity == null) {
            return new ArrayList<>();
        }
        List<WorkOrderMaterialCheckMaterialEntity> list = new ArrayList<>();
        List<BomRawMaterialEntity> bomRawMaterialEntities = bomEntity.getBomRawMaterialEntities();
        for (BomRawMaterialEntity bomRawMaterialEntity : bomRawMaterialEntities) {
            list.add(WorkOrderMaterialCheckMaterialEntity.builder()
                    .materialCode(bomRawMaterialEntity.getCode())
                    .skuId(bomRawMaterialEntity.getSkuId())
                    .bomNumerator(bomRawMaterialEntity.getNum())
                    .bomDenominator(bomRawMaterialEntity.getNumber())
                    .subType(BomItemTypeEnum.ORDINARY_PARTS.getCode())
                    .build());
            // 查询替代料列表
            String replaceMaterialId = bomRawMaterialEntity.getReplaceMaterialId();
            if (StringUtils.isBlank(replaceMaterialId)) {
                continue;
            }
            ReplaceSchemeSelectDTO selectDTO = ReplaceSchemeSelectDTO.builder().replaceMaterialIds(replaceMaterialId)
                    .showType(ShowTypeEnum.MATERIAL.getType()).build();
            Page<ReplaceSchemeEntity> schemeEntityPage = replaceSchemeService.getList(selectDTO);
            List<ReplaceSchemeMaterialEntity> replaceList = schemeEntityPage.getRecords()
                    .stream().map(ReplaceSchemeEntity::getSchemeMaterialEntity).collect(Collectors.toList());
            for (ReplaceSchemeMaterialEntity schemeMaterialEntity : replaceList) {
                list.add(WorkOrderMaterialCheckMaterialEntity.builder()
                        .materialCode(schemeMaterialEntity.getReplaceMaterialCode())
                        .mainMaterialCode(bomRawMaterialEntity.getCode())
                        .skuId(schemeMaterialEntity.getSkuId())
                        .subType(BomItemTypeEnum.REPLACE_ITEM.getCode())
                        .replaceMaterialId(replaceMaterialId)
                        .selectedReplaceMaterialId(replaceMaterialId)
                        .build());
            }
        }
        boolean materialCheckReplace = false;
        Date date = new Date();
        for (WorkOrderMaterialCheckMaterialEntity entity : list) {
            entity.setWorkOrderNumber(workOrderNumber);
            entity.setCreateBy(workOrderEntity.getUpdateBy());
            entity.setCreateTime(date);
            entity.setUpdateBy(workOrderEntity.getUpdateBy());
            entity.setUpdateTime(date);
            if (BomItemTypeEnum.REPLACE_ITEM.getCode() == entity.getSubType()) {
                materialCheckReplace = true;
            }
        }
        this.saveBatch(list);
        // 更新是否支持替代料标识
        LambdaUpdateWrapper<WorkOrderEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(WorkOrderEntity::getWorkOrderNumber, workOrderNumber)
                .set(WorkOrderEntity::getMaterialCheckReplace, materialCheckReplace);
        WorkOrderEntity build = WorkOrderEntity.builder().workOrderNumber(workOrderNumber)
                .materialCheckReplace(materialCheckReplace).build();
        workOrderMapper.update(build, wrapper);
        return list;
    }

    @Override
    public void update(WorkOrderEntity workOrderEntity) {
        List<WorkOrderMaterialCheckMaterialEntity> list = workOrderEntity.getCheckMaterialList();
        Date date = new Date();
        for (WorkOrderMaterialCheckMaterialEntity entity : list) {
            entity.setUpdateTime(date);
            entity.setUpdateBy(workOrderEntity.getUpdateBy());
        }
        //更新上料防错物料信息
        this.updateBatchById(list);
    }

    @Override
    public List<WorkOrderMaterialCheckMaterialEntity> getCheckMaterials(WorkOrderEntity workOrderEntity) {
        List<WorkOrderMaterialCheckMaterialEntity> list = this.lambdaQuery()
                .eq(WorkOrderMaterialCheckMaterialEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber()).list();
        if (CollectionUtils.isEmpty(list)) {
            // 补全历史数据
            list = this.add(workOrderEntity);
            if (CollectionUtils.isEmpty(list)) {
                return new ArrayList<>();
            }
        }
        Map<String, String> feedProcedureNameMap = new HashMap<>();
        Map<String, List<ProcedureMaterialUsedEntity>> feedProcedureMap = new HashMap<>();
        for (WorkOrderMaterialCheckMaterialEntity entity : list) {
            // 设置子项类型名称
            entity.setSubTypeName(BomItemTypeEnum.getNameByCode(entity.getSubType()));
            // 设置物料字段
            entity.setMaterialFields(materialService.getEntityByCodeAndSkuId(entity.getMaterialCode(), entity.getSkuId()));
            // 设置上料工序
            if (BomItemTypeEnum.ORDINARY_PARTS.getCode() == entity.getSubType()) {
                String feedProcedureNames = feedProcedureNameMap.get(entity.getMaterialCode());
                List<ProcedureMaterialUsedEntity> procedureMaterialUsedEntityList= feedProcedureMap.get(entity.getMaterialCode());
                if (feedProcedureNames != null) {
                    entity.setFeedProcedureNames(feedProcedureNames);
                    entity.setProcedureMaterialUsedList(procedureMaterialUsedEntityList);
                    continue;
                }
                procedureMaterialUsedEntityList =  procedureMaterialUsedService.lambdaQuery()
                        .eq(ProcedureMaterialUsedEntity::getCraftId, workOrderEntity.getCraftId())
                        .eq(ProcedureMaterialUsedEntity::getMaterialCode, entity.getMaterialCode()).list();
                entity.setProcedureMaterialUsedList(procedureMaterialUsedEntityList);
                List<Integer> craftProcedureIds = procedureMaterialUsedEntityList
                        .stream().map(ProcedureMaterialUsedEntity::getProcedureId).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(craftProcedureIds)) {
                    feedProcedureNames = "";
                } else {
                    LambdaQueryWrapper<CraftProcedureEntity> wrapper = new LambdaQueryWrapper<>();
                    wrapper.in(CraftProcedureEntity::getId, craftProcedureIds);
                    feedProcedureNames = craftProcedureMapper.selectList(wrapper).stream()
                            .map(CraftProcedureEntity::getProcedureName).collect(Collectors.joining(Constants.SEP));
                }
                entity.setFeedProcedureNames(feedProcedureNames);
                feedProcedureNameMap.put(entity.getMaterialCode(), feedProcedureNames);
            } else {
                // 替代件与标准件保持一致
                entity.setFeedProcedureNames(feedProcedureNameMap.get(entity.getMainMaterialCode()));
            }
        }
        return list;
    }

}
