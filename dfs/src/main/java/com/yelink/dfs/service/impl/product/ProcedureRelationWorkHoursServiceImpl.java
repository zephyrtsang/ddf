package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.model.VersionModelIdEnum;
import com.yelink.dfs.entity.common.VersionChangeDTO;
import com.yelink.dfs.entity.common.config.dto.CraftDefaultConfigDTO;
import com.yelink.dfs.entity.product.ProcedureRelationWorkHoursEntity;
import com.yelink.dfs.mapper.product.ProcedureRelationWorkHoursMapper;
import com.yelink.dfs.service.common.VersionChangeRecordService;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfs.service.product.ProcedureRelationWorkHoursService;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-05-25 16:37
 */
@Service
public class ProcedureRelationWorkHoursServiceImpl extends ServiceImpl<ProcedureRelationWorkHoursMapper, ProcedureRelationWorkHoursEntity> implements ProcedureRelationWorkHoursService {

    @Autowired
    private BusinessConfigService businessConfigService;
    @Resource
    private VersionChangeRecordService versionChangeRecordService;

    @Override
    public ProcedureRelationWorkHoursEntity updateEntityById(ProcedureRelationWorkHoursEntity entity) {
        ProcedureRelationWorkHoursEntity one = this.lambdaQuery()
                .eq(ProcedureRelationWorkHoursEntity::getCraftId, entity.getCraftId())
                .eq(ProcedureRelationWorkHoursEntity::getProcedureId, entity.getProcedureId())
                .one();

        // 如果标准调试工时单位、加工工时单位、缺省工时单位为空，则通过业务配置获取单位默认值
        String processingHoursUnit = entity.getProcessingHoursUnit();
        String preparationTimeUnit = entity.getPreparationTimeUnit();
        String defaultTimeUnit = entity.getDefaultTimeUnit();
        FullPathCodeDTO dto = FullPathCodeDTO.builder().fullPathCode(ConfigConstant.BOM_RAW_MATERIAL_CONFIG).build();
        CraftDefaultConfigDTO configDTO = businessConfigService.getValueDto(dto, CraftDefaultConfigDTO.class);
        if (Objects.isNull(processingHoursUnit)) {
            processingHoursUnit = configDTO.getCraftWorkHourProcessingHoursUnitDefault();
        }
        if (Objects.isNull(preparationTimeUnit)) {
            preparationTimeUnit = configDTO.getCraftWorkHourPreparationTimeUnitDefault();
        }
        if (Objects.isNull(defaultTimeUnit)) {
            defaultTimeUnit = configDTO.getCraftWorkHourDefaultTimeUnitDefault();
        }

        if (one == null) {
            entity.setId(null);
            entity.setPreparationTimeUnit(preparationTimeUnit);
            entity.setProcessingHoursUnit(processingHoursUnit);
            entity.setDefaultTimeUnit(defaultTimeUnit);
            if (StringUtils.isBlank(entity.getTheoryHoursUnit())) {
                entity.setTheoryHoursUnit(processingHoursUnit);
            }
            save(entity);
        } else {
            entity.setId(one.getId());
            this.updateById(entity);
        }
        return entity;
    }

    @Override
    public List<ProcedureRelationWorkHoursEntity> getRelationWorkHours(Integer craftProcedureId, Integer craftId) {
        return this.lambdaQuery().eq(ProcedureRelationWorkHoursEntity::getCraftId, craftId)
                .eq(ProcedureRelationWorkHoursEntity::getProcedureId, craftProcedureId).list();
    }
}
