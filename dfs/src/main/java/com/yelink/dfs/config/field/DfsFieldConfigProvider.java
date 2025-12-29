package com.yelink.dfs.config.field;

import com.yelink.dfscommon.api.dfs.FormFieldInterface;
import com.yelink.dfscommon.dto.common.config.FullRouteCodeDTO;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.orm.config.FieldConfigProvider;
import com.yelink.filter.orm.config.FieldConfigService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AMS模块的字段配置提供者实现
 * 通过FormFieldInterface获取字段配置信息
 *
 * @author cwp
 * @date 2025/8/15
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DfsFieldConfigProvider implements FieldConfigProvider {
    
    private final FormFieldInterface formFieldInterface;
    
    @Override
    public List<FieldConfigService.FormFieldConfigDTO> getFieldConfigs(String fullPathCode) {
        if (StringUtils.isEmpty(fullPathCode)) {
            return Collections.emptyList();
        }
        
        try {
            FullRouteCodeDTO request = FullRouteCodeDTO.builder()
                    .fullPathCode(fullPathCode)
                    .build();
            
            // 调用接口获取FormFieldNameDTO列表
            List<FormFieldNameDTO> nameConfigList = JacksonUtil.getResponseArray(
                    formFieldInterface.detailRuleByFullPathCode(request),
                    FormFieldNameDTO.class
            );
            
            if (nameConfigList == null) {
                return Collections.emptyList();
            }
            
            // 转换为通用的FormFieldConfigDTO格式
            return nameConfigList.stream()
                    .map(this::convertToFormFieldConfigDTO)
                    .collect(Collectors.toList());
            
        } catch (Exception e) {
            log.warn("Failed to fetch field configs from FormFieldInterface for fullPathCode: {}", fullPathCode, e);
            return Collections.emptyList();
        }
    }
    
    /**
     * 转换FormFieldNameDTO为FormFieldConfigDTO
     */
    private FieldConfigService.FormFieldConfigDTO convertToFormFieldConfigDTO(FormFieldNameDTO nameDTO) {
        FieldConfigService.FormFieldConfigDTO configDTO = new FieldConfigService.FormFieldConfigDTO();
        configDTO.setFieldCode(nameDTO.getFieldCode());
        configDTO.setFieldCustomName(nameDTO.getFieldCustomName());
        configDTO.setFieldDefaultName(nameDTO.getFieldDefaultName());
        configDTO.setModuleCode(nameDTO.getModuleCode());
        configDTO.setIsShow(nameDTO.getIsShow());
        
        return configDTO;
    }
    
    /**
     * FormFieldNameDTO的内部类定义，对应接口返回的数据结构
     */
    @Data
    private static class FormFieldNameDTO {
        private String fieldCode;
        private String fieldCustomName;
        private String fieldDefaultName;
        private String moduleCode;
        private Boolean isShow;
    }
}
