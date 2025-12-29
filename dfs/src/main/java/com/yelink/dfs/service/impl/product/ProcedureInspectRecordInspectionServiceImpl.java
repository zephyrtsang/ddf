package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.constant.product.DataTypeEnum;
import com.yelink.dfs.constant.product.InspectComparatorEnum;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.product.ProcedureInspectRecordEntity;
import com.yelink.dfs.entity.product.ProcedureInspectRecordInspectionEntity;
import com.yelink.dfs.mapper.product.ProcedureInspectRecordInspectionMapper;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.product.ProcedureInspectRecordInspectionService;
import com.yelink.dfscommon.constant.Constant;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
@Service
public class ProcedureInspectRecordInspectionServiceImpl extends ServiceImpl<ProcedureInspectRecordInspectionMapper, ProcedureInspectRecordInspectionEntity> implements ProcedureInspectRecordInspectionService {

    @Resource
    private BaseTypeService baseTypeService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(List<ProcedureInspectRecordEntity> recordEntities) {
        if (CollectionUtils.isEmpty(recordEntities)) {
            return;
        }
        List<ProcedureInspectRecordInspectionEntity> list = new ArrayList<>();
        for (ProcedureInspectRecordEntity recordEntity : recordEntities) {
            ProcedureInspectRecordInspectionEntity inspectionEntity = recordEntity.getInspectionEntity();
            if (inspectionEntity == null) {
                continue;
            }
            inspectionEntity.setRecordId(recordEntity.getId());
            list.add(inspectionEntity);
        }
        saveBatch(list);
    }

    @Override
    public Map<Integer, ProcedureInspectRecordInspectionEntity> getRecordInspectionMap(List<Integer> procedureInspectRecordIds) {
        if (CollectionUtils.isEmpty(procedureInspectRecordIds)) {
            return Map.of();
        }
        // 查询检验类型
        List<TypeEnumDTO> types = baseTypeService.getTypeList(DictTypeEnum.PROCEDURE_INSPECTION_ITEM_TYPE.getType(), null);
        Map<String, String> typeCodeNameMap = types.stream().filter(e -> StringUtils.isNotBlank(e.getName()) && StringUtils.isNotBlank(e.getCode()))
                .collect(Collectors.toMap(TypeEnumDTO::getCode, TypeEnumDTO::getName, (v1, v2) -> v1));
        // 检验项目组
        List<TypeEnumDTO> groupList = baseTypeService.getTypeList(DictTypeEnum.PROCEDURE_INSPECTION_GROUP.getType(), null);
        Map<String, String> groupNameMap = groupList.stream().filter(e -> StringUtils.isNotBlank(e.getName()) && StringUtils.isNotBlank(e.getCode()))
                .collect(Collectors.toMap(TypeEnumDTO::getCode, TypeEnumDTO::getName, (v1, v2) -> v1));

        List<ProcedureInspectRecordInspectionEntity> list = this.lambdaQuery().in(ProcedureInspectRecordInspectionEntity::getRecordId, procedureInspectRecordIds).list();
        for (ProcedureInspectRecordInspectionEntity entity : list) {
            entity.setComparatorName(InspectComparatorEnum.getNameByCode(entity.getComparator()));
            entity.setDataTypeName(DataTypeEnum.getNameByCode(entity.getDataType()));
            if (StringUtils.isNotBlank(entity.getInspectType())) {
                String[] inspectTypeCodes = entity.getInspectType().split(Constant.SEP);
                String inspectTypeNames = Arrays.stream(inspectTypeCodes).map(typeCodeNameMap::get).collect(Collectors.joining(Constant.SEP));
                entity.setInspectTypeName(inspectTypeNames);
            }
            entity.setGroupName(groupNameMap.get(entity.getGroupCode()));
        }
        return list.stream().collect(Collectors.toMap(ProcedureInspectRecordInspectionEntity::getRecordId, e -> e));
    }
}
