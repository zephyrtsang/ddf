package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.entity.product.MaterialConfigFieldEntity;
import com.yelink.dfs.entity.product.MaterialTypeConfigFieldEntity;
import com.yelink.dfs.open.v2.common.config.vo.MaterialExtendUsingFieldVO;
import com.yelink.dfs.mapper.common.DictMapper;
import com.yelink.dfs.mapper.product.MaterialTypeConfigFieldMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.config.FormFieldConfigService;
import com.yelink.dfs.service.common.config.FormFieldRuleConfigService;
import com.yelink.dfs.service.product.MaterialConfigFieldService;
import com.yelink.dfs.service.product.MaterialTypeConfigFieldService;
import com.yelink.dfs.service.target.ApiTransformService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.DictConstant;
import com.yelink.dfscommon.entity.dfs.ApiTransformEntity;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.FormFieldConfigEntity;
import com.yelink.dfscommon.entity.dfs.FormFieldRuleConfigEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-19 16:35
 */
@Slf4j
@Service
public class MaterialTypeConfigFieldServiceImpl extends ServiceImpl<MaterialTypeConfigFieldMapper, MaterialTypeConfigFieldEntity> implements MaterialTypeConfigFieldService, ApplicationRunner {
    @Resource
    private MaterialConfigFieldService materialConfigFieldService;
    @Resource
    private DictMapper dictMapper;
    @Resource
    @Lazy
    private DictService dictService;
    @Resource
    private MaterialTypeConfigFieldService materialTypeConfigFieldService;
    @Resource
    private ApiTransformService apiTransformService;
    @Resource
    @Lazy
    private FormFieldRuleConfigService formFieldRuleConfigService;
    @Resource
    @Lazy
    private FormFieldConfigService formFieldConfigService;


    /**
     * 增加物料类型可配置字段配置
     *
     * @param materialTypeId   物料类型id
     * @param materialTypeName 物料类型名称
     */
    @Override
    public void addMaterialTypeFieldConfig(Integer materialTypeId, String materialTypeName, String userName, List<MaterialTypeConfigFieldEntity> materialTypeConfigFieldEntityList) {
        Date now = new Date();
        //如果为空，添加默认的配置
        if (CollectionUtils.isEmpty(materialTypeConfigFieldEntityList)) {
            List<MaterialConfigFieldEntity> materialConfigFieldEntityList = materialConfigFieldService.list();
            List<MaterialTypeConfigFieldEntity> batchAddList = new ArrayList<>();
            //组装默认的物料字段显示配置
            for (MaterialConfigFieldEntity materialConfigFieldEntity : materialConfigFieldEntityList) {
                batchAddList.add(
                        MaterialTypeConfigFieldEntity.builder()
                                .materialTypeId(materialTypeId)
                                .materialTypeName(materialTypeName)
                                .fieldCode(materialConfigFieldEntity.getFieldCode())
                                .fieldName(materialConfigFieldEntity.getFieldName())
                                .fieldType(materialConfigFieldEntity.getFieldType())
                                .isUsing(materialConfigFieldEntity.getIsUsing())
                                .isNotNull(materialConfigFieldEntity.getIsNotNull())
                                .isChange(materialConfigFieldEntity.getIsChange())
                                .defaultValue(materialConfigFieldEntity.getDefaultValue())
                                .createBy(userName)
                                .createTime(now)
                                .updateTime(now)
                                .build()
                );
            }
            this.saveBatch(batchAddList);
            return;
        }

        //拿到物料的可配置字段
        for (MaterialTypeConfigFieldEntity materialTypeConfigFieldEntity : materialTypeConfigFieldEntityList) {
            materialTypeConfigFieldEntity.setId(null);
            materialTypeConfigFieldEntity.setMaterialTypeId(materialTypeId);
            materialTypeConfigFieldEntity.setMaterialTypeName(materialTypeName);
            materialTypeConfigFieldEntity.setCreateBy(userName);
            materialTypeConfigFieldEntity.setCreateTime(now);
            materialTypeConfigFieldEntity.setUpdateBy(null);
            materialTypeConfigFieldEntity.setUpdateTime(null);
        }
        //增加字段默认配置
        this.saveBatch(materialTypeConfigFieldEntityList);
        // 同步修改到全局配置
//        materialConfigFieldService.syncUpdate(materialTypeConfigFieldEntityList);
    }

    @Override
    public List<String> getNoEnableMaterialFields() {
        // 获取有启用字段全集
        Set<String> enableFields = this.lambdaQuery()
                .eq(MaterialTypeConfigFieldEntity::getIsUsing, true)
                .list()
                .stream()
                .map(MaterialTypeConfigFieldEntity::getFieldCode)
                .collect(Collectors.toSet());
        // 获取可以配置的全部物料字段
//        Set<String> allFields = materialConfigFieldService.lambdaQuery()
//                .select(MaterialConfigFieldEntity::getFieldCode)
//                .list()
//                .stream()
//                .map(MaterialConfigFieldEntity::getFieldCode)
//                .collect(Collectors.toSet());
        List<MaterialExtendUsingFieldVO> fieldVOS = this.listUsing();
        List<String> allFields = fieldVOS.stream().map(MaterialExtendUsingFieldVO::getFieldCode).collect(Collectors.toList());
        allFields.removeAll(enableFields);
        return new ArrayList<>(allFields);
    }

    @Override
    public List<MaterialExtendUsingFieldVO> listUsing() {
        // 3.18需要将一部分物料扩展挪至物料基础字段，为兼容历史数据的展示，统一将这一部分挪动的字段重新挪回物料扩展字段中
        List<String> historyFieldCodes = Arrays.asList("standard", "remark", "drawingNumber", "materialPrice", "loseRate",
                "rawMaterial", "nameEnglish", "minimumProductionLot", "factoryModel","customFieldOne", "customFieldTwo",
                "customFieldThree", "customFieldFour", "customFieldFive", "customFieldSix", "customFieldSeven", "customFieldEight",
                "customFieldNine", "customFieldTen", "customFieldEleven");
        Map<String, String> fieldCustomNameMap = formFieldConfigService.lambdaQuery()
                .eq(FormFieldConfigEntity::getFullPathCode, "material.detail")
                .in(FormFieldConfigEntity::getFieldCode, historyFieldCodes)
                .eq(FormFieldConfigEntity::getTypeCode, DictConstant.CUSTOM_FIELD)
                .list().stream().collect(Collectors.toMap(FormFieldConfigEntity::getFieldCode, FormFieldConfigEntity::getFieldName));
        Map<String, String> fieldDefaultNameMap = formFieldConfigService.lambdaQuery()
                .eq(FormFieldConfigEntity::getFullPathCode, "material.detail")
                .in(FormFieldConfigEntity::getFieldCode, historyFieldCodes)
                .eq(FormFieldConfigEntity::getTypeCode, DictConstant.SYS_FIELD)
                .list().stream().collect(Collectors.toMap(FormFieldConfigEntity::getFieldCode, FormFieldConfigEntity::getFieldName));

        List<MaterialExtendUsingFieldVO> vos = formFieldRuleConfigService.lambdaQuery()
                .eq(FormFieldRuleConfigEntity::getFullPathCode, "material.detail")
                .in(FormFieldRuleConfigEntity::getFieldCode, historyFieldCodes)
                .eq(FormFieldRuleConfigEntity::getIsShow, true)
                .list().stream().map(o -> {
                    String fieldCustomName = fieldCustomNameMap.get(o.getFieldCode());
                    return MaterialExtendUsingFieldVO.builder()
                            .fieldCode(o.getFieldCode())
                            .fieldName(StringUtils.isNotBlank(fieldCustomName) ? fieldCustomName : fieldDefaultNameMap.get(o.getFieldCode()))
                            .build();}
                ).collect(Collectors.toList());
        return vos;
    }

    @Override
    public List<MaterialExtendUsingFieldVO> getMaterialExtendField() {
        List<String> historyFieldCodes = Arrays.asList("customFieldOne", "customFieldTwo",
                "customFieldThree", "customFieldFour", "customFieldFive", "customFieldSix", "customFieldSeven", "customFieldEight",
                "customFieldNine", "customFieldTen", "customFieldEleven");
        Map<String, String> fieldCustomNameMap = formFieldConfigService.lambdaQuery()
                .eq(FormFieldConfigEntity::getFullPathCode, "material.detail")
                .in(FormFieldConfigEntity::getFieldCode, historyFieldCodes)
                .eq(FormFieldConfigEntity::getTypeCode, DictConstant.CUSTOM_FIELD)
                .list().stream().collect(Collectors.toMap(FormFieldConfigEntity::getFieldCode, FormFieldConfigEntity::getFieldName));
        Map<String, String> fieldDefaultNameMap = formFieldConfigService.lambdaQuery()
                .eq(FormFieldConfigEntity::getFullPathCode, "material.detail")
                .in(FormFieldConfigEntity::getFieldCode, historyFieldCodes)
                .eq(FormFieldConfigEntity::getTypeCode, DictConstant.SYS_FIELD)
                .list().stream().collect(Collectors.toMap(FormFieldConfigEntity::getFieldCode, FormFieldConfigEntity::getFieldName));

        List<MaterialExtendUsingFieldVO> vos = formFieldRuleConfigService.lambdaQuery()
                .eq(FormFieldRuleConfigEntity::getFullPathCode, "material.detail")
                .in(FormFieldRuleConfigEntity::getFieldCode, historyFieldCodes)
                .eq(FormFieldRuleConfigEntity::getIsShow, true)
                .list().stream().map(o -> {
                    String fieldCustomName = fieldCustomNameMap.get(o.getFieldCode());
                    return MaterialExtendUsingFieldVO.builder()
                            .fieldCode(o.getFieldCode())
                            .fieldName(StringUtils.isNotBlank(fieldCustomName) ? fieldCustomName : fieldDefaultNameMap.get(o.getFieldCode()))
                            .build();}
                ).collect(Collectors.toList());
        return vos;
    }

    @Override
    public List<MaterialTypeConfigFieldEntity> detailByMaterialTypeId(Integer materialTypeId) {
        List<MaterialTypeConfigFieldEntity> list = materialTypeConfigFieldService.lambdaQuery()
                .eq(MaterialTypeConfigFieldEntity::getMaterialTypeId, materialTypeId)
                .list();
        DictEntity dictEntity = dictService.lambdaQuery().eq(DictEntity::getId, materialTypeId)
                .eq(DictEntity::getType, DictTypeEnum.MATERIAL_TYPE.getType()).one();
        // 查询关联的物料扩展字段是否启用
        List<FormFieldRuleConfigEntity> extendRuleConfigEntities = formFieldRuleConfigService.lambdaQuery().eq(FormFieldRuleConfigEntity::getFullPathCode, "material.detail")
                .eq(FormFieldRuleConfigEntity::getModuleCode, Constants.MATERIAL_EXTEND_FIELD).list();
        Map<String, Boolean> map = extendRuleConfigEntities.stream().collect(Collectors.toMap(FormFieldRuleConfigEntity::getFieldCode, FormFieldRuleConfigEntity::getIsShow));
        for (MaterialTypeConfigFieldEntity typeConfigField : list) {
            typeConfigField.setRelatedFieldEnable(map.get(typeConfigField.getFieldCode()));
            // 获取API对象
            if (StringUtils.isNotBlank(typeConfigField.getRelatedApiCode())) {
                ApiTransformEntity apiTransformEntity = apiTransformService.lambdaQuery().eq(ApiTransformEntity::getCode, typeConfigField.getRelatedApiCode()).one();
                typeConfigField.setRelatedApiEntity(apiTransformEntity);
            }
        }
        // 3.18需要将一部分物料扩展挪至物料基础字段，为兼容历史数据的展示，统一将这一部分挪动的字段重新挪回物料扩展字段中
        List<String> historyFieldCodes = Arrays.asList("standard", "remark", "drawingNumber", "materialPrice", "loseRate", "rawMaterial", "nameEnglish", "minimumProductionLot", "factoryModel");
        List<FormFieldRuleConfigEntity> baseRuleConfigEntities = formFieldRuleConfigService.lambdaQuery()
                .eq(FormFieldRuleConfigEntity::getFullPathCode, "material.detail")
                .in(FormFieldRuleConfigEntity::getFieldCode, historyFieldCodes)
                .eq(FormFieldRuleConfigEntity::getIsShow, true)
                .list();
        Map<String, String> fieldCustomNameMap = formFieldConfigService.lambdaQuery()
                .eq(FormFieldConfigEntity::getFullPathCode, "material.detail")
                .in(FormFieldConfigEntity::getFieldCode, historyFieldCodes)
                .eq(FormFieldConfigEntity::getTypeCode, DictConstant.CUSTOM_FIELD)
                .list().stream().collect(Collectors.toMap(FormFieldConfigEntity::getFieldCode, FormFieldConfigEntity::getFieldName));
        Map<String, String> fieldDefaultNameMap = formFieldConfigService.lambdaQuery()
                .eq(FormFieldConfigEntity::getFullPathCode, "material.detail")
                .in(FormFieldConfigEntity::getFieldCode, historyFieldCodes)
                .eq(FormFieldConfigEntity::getTypeCode, DictConstant.SYS_FIELD)
                .list().stream().collect(Collectors.toMap(FormFieldConfigEntity::getFieldCode, FormFieldConfigEntity::getFieldName));
        for (FormFieldRuleConfigEntity ruleConfigEntity : baseRuleConfigEntities) {
            String fieldCustomName = fieldCustomNameMap.get(ruleConfigEntity.getFieldCode());
            MaterialTypeConfigFieldEntity build = MaterialTypeConfigFieldEntity.builder()
                    .materialTypeId(materialTypeId)
                    .materialTypeName(Objects.isNull(dictEntity) ? null : dictEntity.getName())
                    .fieldCode(ruleConfigEntity.getFieldCode())
                    .fieldName(StringUtils.isNotBlank(fieldCustomName) ? fieldCustomName : fieldDefaultNameMap.get(ruleConfigEntity.getFieldCode()))
                    .build();
            list.add(build);
        }
        return list;
    }

    @Override
    public List<MaterialConfigFieldEntity> list(Integer isUsing) {
        List<String> extendFieldCodes = Arrays.asList("customFieldOne", "customFieldTwo", "customFieldThree", "customFieldFour", "customFieldFive",
                "customFieldSix", "customFieldSeven", "customFieldEight", "customFieldNine", "customFieldTen", "customFieldEleven");
        Map<String, String> fieldCustomNameMap = formFieldConfigService.lambdaQuery()
                .eq(FormFieldConfigEntity::getFullPathCode, "material.detail")
                .in(FormFieldConfigEntity::getFieldCode, extendFieldCodes)
                .eq(FormFieldConfigEntity::getTypeCode, DictConstant.CUSTOM_FIELD)
                .list().stream().collect(Collectors.toMap(FormFieldConfigEntity::getFieldCode, FormFieldConfigEntity::getFieldName));
        Map<String, String> fieldDefaultNameMap = formFieldConfigService.lambdaQuery()
                .eq(FormFieldConfigEntity::getFullPathCode, "material.detail")
                .in(FormFieldConfigEntity::getFieldCode, extendFieldCodes)
                .eq(FormFieldConfigEntity::getTypeCode, DictConstant.SYS_FIELD)
                .list().stream().collect(Collectors.toMap(FormFieldConfigEntity::getFieldCode, FormFieldConfigEntity::getFieldName));
        List<MaterialConfigFieldEntity> list = formFieldRuleConfigService.lambdaQuery()
                .eq(FormFieldRuleConfigEntity::getFullPathCode, "material.detail")
                .eq(FormFieldRuleConfigEntity::getModuleCode, Constants.MATERIAL_EXTEND_FIELD)
                .eq(Objects.nonNull(isUsing) && isUsing == 1, FormFieldRuleConfigEntity::getIsShow, true)
                .list().stream().map(o -> {
                            String fieldCustomName = fieldCustomNameMap.get(o.getFieldCode());
                            return MaterialConfigFieldEntity.builder()
                                    .fieldCode(o.getFieldCode())
                                    .defaultFieldName(fieldDefaultNameMap.get(o.getFieldCode()))
                                    .fieldName(StringUtils.isNotBlank(fieldCustomName) ? fieldCustomName : fieldDefaultNameMap.get(o.getFieldCode()))
                                    .fieldType("input")
                                    .isUsing(o.getIsShow())
                                    .isNotNull(o.getIsNeed())
                                    .isChange(o.getIsEdit())
                                    .build();
                        }
                ).collect(Collectors.toList());
        return list;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            //对历史物料类型配置默认值
            List<MaterialConfigFieldEntity> materialConfigFieldEntityList = materialConfigFieldService.list();
            if (CollectionUtils.isEmpty(materialConfigFieldEntityList)) {
                log.error("未配置物料默认扩展字段");
                return;
            }
            LambdaQueryWrapper<DictEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(DictEntity::getType, DictTypeEnum.MATERIAL_TYPE.getType());
            List<DictEntity> dictEntityList = dictMapper.selectList(lambdaQueryWrapper);
            if (CollectionUtils.isEmpty(dictEntityList)) {
                log.error("未配置物料类型");
                return;
            }
            List<MaterialTypeConfigFieldEntity> materialTypeConfigFieldEntityList = this.list();
            Set<String> set = new HashSet<>();
            for (MaterialTypeConfigFieldEntity materialTypeConfigFieldEntity : materialTypeConfigFieldEntityList) {
                set.add(materialTypeConfigFieldEntity.getMaterialTypeId() + materialTypeConfigFieldEntity.getFieldCode());
            }
            List<MaterialTypeConfigFieldEntity> materialTypeConfigFieldEntityListAdd = new ArrayList<>();
            for (DictEntity dictEntity : dictEntityList) {
                for (MaterialConfigFieldEntity materialConfigFieldEntity : materialConfigFieldEntityList) {
                    if (!set.contains(dictEntity.getId() + materialConfigFieldEntity.getFieldCode())) {
                        MaterialTypeConfigFieldEntity materialTypeConfigFieldEntity = MaterialTypeConfigFieldEntity.builder()
                                .materialTypeId(dictEntity.getId())
                                .materialTypeName(dictEntity.getName())
                                .fieldCode(materialConfigFieldEntity.getFieldCode())
                                .fieldName(materialConfigFieldEntity.getFieldName())
                                .fieldType(materialConfigFieldEntity.getFieldType())
                                .isUsing(materialConfigFieldEntity.getIsUsing())
                                .isNotNull(materialConfigFieldEntity.getIsNotNull())
                                .isChange(materialConfigFieldEntity.getIsChange())
                                .defaultValue(materialConfigFieldEntity.getDefaultValue())
                                .createBy("admin")
                                .createTime(new Date())
                                .remark("系统自动默认配置")
                                .build();
                        materialTypeConfigFieldEntityListAdd.add(materialTypeConfigFieldEntity);
                    }
                }
            }
            this.saveBatch(materialTypeConfigFieldEntityListAdd);
        } catch (Exception e) {
            log.error("对历史物料类型补全扩展字段配置失败，请升级人员定位处理!", e);
        }
    }
}
