package com.yelink.dfs.filter.selection.provider;

import com.yelink.dfs.service.common.config.OrderTypeConfigService;
import com.yelink.dfscommon.dto.common.config.BusinessTypeListVO;
import com.yelink.dfscommon.dto.common.config.OrderTypeSelectDTO;
import com.yelink.filter.orm.metadata.SelectionOption;
import com.yelink.filter.orm.selection.DynamicSelectionProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 单据类型动态选择提供器 从外部系统获取单据类型列表
 *
 * @author cwp
 * @date 2025/8/15
 */
@Slf4j
@Component("businessTypeProvider")
@RequiredArgsConstructor
public class BusinessTypeProvider implements DynamicSelectionProvider {
    
    private final OrderTypeConfigService orderTypeConfigService;
    
    @Override
    public List<SelectionOption> getSelectionOptions(Map<String, Object> parameters) {
        try {
            // 从参数中获取必要的信息
            String categoryCode = (String) parameters.get("categoryCode");
            
            // 调用外部系统接口获取单据类型
            return fetchFromExternalSystem(categoryCode);
            
        } catch (Exception e) {
            log.error("获取单据类型选择项失败", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 从外部系统获取单据类型
     */
    private List<SelectionOption> fetchFromExternalSystem(String systemCode) {
        try {
            List<BusinessTypeListVO> businessTypeListVOS = orderTypeConfigService.getOrderTypeListByOrderCategory(OrderTypeSelectDTO.builder().categoryCode(systemCode).build());
            Map<String, String> businessMap = businessTypeListVOS.stream().collect(Collectors.toMap(BusinessTypeListVO::getBusinessTypeCode, BusinessTypeListVO::getBusinessTypeName));
            List<SelectionOption> options = new ArrayList<>();
            
            businessMap.forEach((k,v) -> {
                options.add(new SelectionOption(k, v));
            });
            return options;
        } catch (Exception e) {
            log.error("Failed to fetch external system: systemCode={}", systemCode, e);
            return Collections.emptyList();
        }
    }
}
