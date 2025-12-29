package com.yelink.dfs.filter.field.config;

import com.yelink.dfs.open.v2.common.config.vo.MaterialExtendUsingFieldVO;
import com.yelink.dfs.service.product.MaterialTypeConfigFieldService;
import com.yelink.filter.orm.config.FieldConfigProvider;
import com.yelink.filter.orm.config.FieldConfigService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhenghengqiu
 * @Date 2025/9/6 16:35
 */
@Slf4j
@Component
public abstract class NoFieldConfig {

    @Resource
    private FieldConfigProvider fieldConfigProvider;
    @Resource
    private MaterialTypeConfigFieldService materialTypeConfigFieldService;

    /**
     * 判断是否支持指定的模型类
     *
     * @param modelClass 模型类
     * @return 是否支持
     */
    public abstract boolean supports(Class<?> modelClass);

    /**
     * 获取字段配置
     *
     * @return
     */
    public abstract List<FieldConfigService.FormFieldConfigDTO> getFieldConfigs();

    /**
     * 创建字段配置
     *
     * @param fieldCode
     * @param customName
     * @param fieldPath
     * @return
     */
    public FieldConfigService.FormFieldConfigDTO createLocalFieldConfig(String fieldCode, String customName, String fieldPath) {
        return createFieldConfig(fieldCode, customName, fieldPath, true, "local");
    }

    /**
     * 创建字段配置
     *
     * @param fieldCode
     * @param customName
     * @param fieldPath
     * @param isShow
     * @param moduleCode
     * @return
     */
    public FieldConfigService.FormFieldConfigDTO createFieldConfig(String fieldCode, String customName, String fieldPath, Boolean isShow, String moduleCode) {
        FieldConfigService.FormFieldConfigDTO config = new FieldConfigService.FormFieldConfigDTO();
        config.setFieldCode(fieldCode);
        config.setFieldCustomName(customName);
        config.setFieldPath(fieldPath);
        config.setIsShow(isShow);
        config.setModuleCode(moduleCode); // 标识为本地构建的配置
        return config;
    }

    /**
     * 获取物料字段配置
     *
     * @param fieldPathPrefix
     * @return
     */
    public List<FieldConfigService.FormFieldConfigDTO> getMaterialFieldConfigs(String fieldPathPrefix) {
        List<FieldConfigService.FormFieldConfigDTO> configs = fieldConfigProvider.getFieldConfigs("material.list");
        for (FieldConfigService.FormFieldConfigDTO config : configs) {
            config.setFieldPath(fieldPathPrefix + "." + config.getFieldCode());
        }
        return configs;
    }

    /**
     * 获取旧物料字段配置
     *
     * @param fieldPathPrefix
     * @return
     */
    public List<FieldConfigService.FormFieldConfigDTO> getOldMaterialFieldConfigs(String fieldPathPrefix) {
        List<FieldConfigService.FormFieldConfigDTO> configs = new ArrayList<>();
        List<MaterialExtendUsingFieldVO> list = materialTypeConfigFieldService.listUsing();
        for (MaterialExtendUsingFieldVO fieldEntity : list) {
            FieldConfigService.FormFieldConfigDTO config = new FieldConfigService.FormFieldConfigDTO();
            config.setFieldCode(fieldEntity.getFieldCode());
            config.setFieldCustomName(fieldEntity.getFieldName());
            config.setFieldPath(fieldPathPrefix + "." + fieldEntity.getFieldCode());
            config.setIsShow(true);
            config.setModuleCode("materialBaseField"); // 标识为本地构建的配置
            configs.add(config);
        }
        return configs;
    }

}
