package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.common.config.dto.CraftRequiredConfDTO;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.product.ProcessParameterConfigEntity;
import com.yelink.dfs.mapper.product.ProcessParameterConfigMapper;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.product.ProcessParameterConfigService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author Chensn
 * @Date 2021-03-24 10:40
 */
@Service
public class ProcessParameterConfigServiceImpl extends ServiceImpl<ProcessParameterConfigMapper, ProcessParameterConfigEntity> implements ProcessParameterConfigService {

    @Resource
    private BusinessConfigService businessConfigService;

    @Resource
    private ModelService modelService;

    @Override
    public List<ProcessParameterConfigEntity> getConfigList(Integer craftProcedureId, Integer craftId) {
        List<ProcessParameterConfigEntity> results = lambdaQuery()
                .eq(ProcessParameterConfigEntity::getCraftId, craftId)
                .eq(ProcessParameterConfigEntity::getCraftProcedureId, craftProcedureId)
                .list();
        showName(results);
        return results;
    }

    private void showName(List<ProcessParameterConfigEntity> results) {
        List<Integer> deviceModelIds = results.stream().map(ProcessParameterConfigEntity::getDeviceModelId).filter(Objects::nonNull).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(deviceModelIds)) {
            return;
        }
        List<ModelEntity> models = modelService.listByIds(deviceModelIds);
        Map<Integer, String> modelIdNameMap = models.stream().collect(Collectors.toMap(ModelEntity::getId, ModelEntity::getName));
        for (ProcessParameterConfigEntity result : results) {
            if(result.getDeviceModelId() != null) {
                String modelName = modelIdNameMap.getOrDefault(result.getDeviceModelId(), String.format("该模型id=%s已删除", result.getDeviceModelId()));
                result.setDeviceModelName(modelName);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveBatchConfig(List<ProcessParameterConfigEntity> configEntities) {
        if (CollectionUtils.isEmpty(configEntities)) {
            throw new ResponseException(RespCodeEnum.PROCEDURE_PROCESS_PARAMETER_IS_NULL);
        }
        boolean uncheck = configEntities.stream().anyMatch(o -> o.getCraftId() == null || o.getCraftProcedureId() == null);
        if (uncheck) {
            throw new ResponseException("工艺工序id和工序id不能为空");
        }
        checkProcessParameterConfigs(configEntities);
        // 获取默认值时，会删除原来的数据
        Integer craftId = configEntities.get(0).getCraftId();
        Integer craftProcedureId = configEntities.get(0).getCraftProcedureId();
        this.lambdaUpdate().eq(ProcessParameterConfigEntity::getCraftId, craftId)
                .eq(ProcessParameterConfigEntity::getCraftProcedureId, craftProcedureId)
                .remove();
        configEntities.forEach(o -> o.setId(null));
        boolean r = this.saveOrUpdateBatch(configEntities);
        configEntities.stream().map(ProcessParameterConfigEntity::getCraftProcedureId).distinct().forEach(this::cleanDirtyDeviceModelId);
        return r;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateBatchConfig(List<ProcessParameterConfigEntity> configEntities) {
        if (configEntities.stream().anyMatch(o -> o.getId() == null)) {
            throw new ResponseException("id不能为空");
        }
        checkProcessParameterConfigs(configEntities);
        boolean r = this.updateBatchById(configEntities);
        configEntities.stream().map(ProcessParameterConfigEntity::getCraftProcedureId).distinct().forEach(this::cleanDirtyDeviceModelId);
        return r;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveConfig(ProcessParameterConfigEntity configEntity) {
        if (Objects.isNull(configEntity.getCraftId()) || Objects.isNull(configEntity.getCraftProcedureId())) {
            throw new ResponseException("工艺工序id和工序id不能为空");
        }
        // 根据业务配置判断参数值是否必填
        FullPathCodeDTO dto = FullPathCodeDTO.builder()
                .fullPathCode(ConfigConstant.CRAFT_REQUIRED_CONF).build();
        CraftRequiredConfDTO config = businessConfigService.getValueDto(dto, CraftRequiredConfDTO.class);
        if (config.getCraftProcessParameterValueRequired() && StringUtils.isBlank(configEntity.getParameterValue())) {
            throw new ResponseException(RespCodeEnum.CRAFT_PARAMETER_VALUE_IS_NULL);
        }
        // 同个工艺工序下，编码和名称都不能重复
        fieldJudge(configEntity);
        this.checkProcessParameterConfigs(Collections.singletonList(configEntity));
        this.save(configEntity);
        this.cleanDirtyDeviceModelId(configEntity.getCraftProcedureId());
    }

    /**
     * 用于清除工艺工序配置的脏数据
     * eg: 关联的设备模型被删除
     * @param craftProcedureId 工艺工序id
     */
    private void cleanDirtyDeviceModelId(Integer craftProcedureId) {
        List<ProcessParameterConfigEntity> configs = this.lambdaQuery().eq(ProcessParameterConfigEntity::getCraftProcedureId, craftProcedureId).list();
        List<Integer> deviceModelIds = configs.stream().map(ProcessParameterConfigEntity::getDeviceModelId).distinct().filter(Objects::nonNull).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(deviceModelIds)) {
            return;
        }
        List<ModelEntity> deviceModel = modelService.listByIds(deviceModelIds);
        Set<Integer> existsModelIdSet = deviceModel.stream().map(ModelEntity::getId).collect(Collectors.toSet());
        // 需要改变的配置id集合
        List<Integer> updateConfigIds = configs.stream().filter(e -> !existsModelIdSet.contains(e.getDeviceModelId())).map(ProcessParameterConfigEntity::getId).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(updateConfigIds)) {
            return;
        }
        this.lambdaUpdate().in(ProcessParameterConfigEntity::getId, updateConfigIds)
                .set(ProcessParameterConfigEntity::getDeviceModelId, null)
                .update();
    }

    /**
     * 如果填了设备模型, 则校验对应的项是否存在
     * @param configs 工艺参数列表
     */
    private void checkProcessParameterConfigs(List<ProcessParameterConfigEntity> configs) {
        List<Integer> deviceModelIds = configs.stream().map(ProcessParameterConfigEntity::getDeviceModelId).filter(Objects::nonNull).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(deviceModelIds)) {
            return;
        }
        List<Integer> distinctDeviceModelIds = deviceModelIds.stream().distinct().collect(Collectors.toList());
        if(deviceModelIds.size() != distinctDeviceModelIds.size()) {
            throw new ResponseException("不允许存在相同的设备类型");
        }
        List<ModelEntity> deviceModel = modelService.listByIds(distinctDeviceModelIds);
        Set<Integer> existsModelIdSet = deviceModel.stream().map(ModelEntity::getId).collect(Collectors.toSet());
        for (ProcessParameterConfigEntity config : configs) {
            if(config.getDeviceModelId() != null) {
                continue;
            }
            if(!existsModelIdSet.contains(config.getDeviceModelId())) {
                throw new ResponseException(String.format("参数编码：[%s]关联的设备模型：[%s]不存在", config.getParameterCoding(), config.getDeviceModelId()));
            }
        }
    }

    /**
     * 同个工艺工序下，编码和名称都不能重复
     */
    private void fieldJudge(ProcessParameterConfigEntity configEntity) {
        Long codeCount = this.lambdaQuery().eq(ProcessParameterConfigEntity::getCraftId, configEntity.getCraftId())
                .eq(ProcessParameterConfigEntity::getCraftProcedureId, configEntity.getCraftProcedureId())
                .eq(ProcessParameterConfigEntity::getParameterCoding, configEntity.getParameterCoding())
                .count();
        if (codeCount > 0) {
            throw new ResponseException(RespCodeEnum.PROCEDURE_PROCESS_PARAMETER_CODE_IS_DUPLICATE);
        }
        Long nameCount = this.lambdaQuery().eq(ProcessParameterConfigEntity::getCraftId, configEntity.getCraftId())
                .eq(ProcessParameterConfigEntity::getCraftProcedureId, configEntity.getCraftProcedureId())
                .eq(ProcessParameterConfigEntity::getParameterName, configEntity.getParameterName())
                .count();
        if (nameCount > 0) {
            throw new ResponseException(RespCodeEnum.PROCEDURE_PROCESS_PARAMETER_NAME_IS_DUPLICATE);
        }
    }
}
