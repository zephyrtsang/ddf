package com.yelink.dfs.filter.field.provider;

import com.yelink.dfs.filter.field.config.NoFieldConfig;
import com.yelink.filter.orm.config.FieldConfigProvider;
import com.yelink.filter.orm.config.FieldConfigService;
import com.yelink.filter.orm.config.impl.EnhancedModelFieldConfigProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 示例：为特定模型创建的专用字段配置提供者
 * 继承增强版Provider，重写相关方法来提供模型特定的配置
 *
 * @author cwp
 * @date 2025/9/5
 */
@Slf4j
@Service
public class NoFieldConfigProvider extends EnhancedModelFieldConfigProvider {

    private final List<NoFieldConfig> noFieldConfigs;

    public NoFieldConfigProvider(FieldConfigProvider fieldConfigProvider, List<NoFieldConfig> noFieldConfigs) {
        super(fieldConfigProvider);
        this.noFieldConfigs = noFieldConfigs;
    }

    @Override
    public int getPriority() {
        return Priority.HIGHEST;
    }

    @Override
    public boolean supports(Class<?> modelClass) {
        // 这里指定支持的具体模型类
        return getConfigClass(modelClass) != null;
    }

    public NoFieldConfig getConfigClass(Class<?> modelClass) {
        if (noFieldConfigs == null) {
            return null;
        }
        return noFieldConfigs.stream()
                .filter(config -> config.supports(modelClass))
                .findFirst()
                .orElse(null);
    }

    @Override
    protected List<FieldConfigService.FormFieldConfigDTO> getLocalFieldConfigs(Class<?> modelClass, Object context) {
        NoFieldConfig configClass = getConfigClass(modelClass);
        if (configClass == null) {
            log.error("未找到对应的本地配置类: modelClassName={}", modelClass.getSimpleName());
            return Collections.emptyList();
        }
        return configClass.getFieldConfigs();
    }

    @Override
    protected boolean hasLocalFieldConfigs(Class<?> modelClass) {
        // 指定哪些模型有本地字段配置
        return this.supports(modelClass);
    }
}
