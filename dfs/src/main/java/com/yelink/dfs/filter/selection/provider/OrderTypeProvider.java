package com.yelink.dfs.filter.selection.provider;

import com.yelink.dfs.service.common.config.OrderTypeConfigService;
import com.yelink.dfscommon.constant.dfs.OrderTypeShowTypeEnum;
import com.yelink.dfscommon.dto.common.config.BusinessTypeListVO;
import com.yelink.dfscommon.dto.common.config.OrderTypeSelectDTO;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.orm.metadata.SelectionOption;
import com.yelink.filter.orm.selection.DynamicSelectionProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 单据类型动态选择提供器 从外部系统获取单据类型列表
 *
 * @author cwp
 * @date 2025/8/15
 */
@Slf4j
@Component("orderTypeProvider")
@RequiredArgsConstructor
public class OrderTypeProvider implements DynamicSelectionProvider {

    private final OrderTypeConfigService orderTypeConfigService;

    @Override
    public List<SelectionOption> getSelectionOptions(Map<String, Object> parameters) {
        try {
            // 从参数中获取必要的信息
            String categoryCode = (String) parameters.get("categoryCode");
            
            // 调用外部系统接口获取单据类型
            List<SelectionOption> options = fetchFromExternalSystem(categoryCode);
            return options;
            
        } catch (Exception e) {
            log.error("获取单据类型选择项失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<SelectionOption> searchSelectionOptions(Map<String, Object> parameters, String searchText,
            Integer limit) {
        try {
            // 获取所有选择项
            List<SelectionOption> allOptions = getSelectionOptions(parameters);
            
            // 如果没有搜索文本，直接返回限制数量的结果
            if (!StringUtils.hasText(searchText)) {
                return allOptions.subList(0, Math.min(allOptions.size(), limit != null ? limit : 20));
            }
            
            // 执行搜索过滤
            String searchLower = searchText.toLowerCase();
            return allOptions.stream()
//                    .filter(option -> option.getLabel().toLowerCase().contains(searchLower) || option.getValue()
//                            .toLowerCase().contains(searchLower)).limit(limit != null ? limit : 20)
                    .filter(option -> option.getLabel().toLowerCase().contains(searchLower)).limit(limit != null ? limit : 20)
                    .collect(java.util.stream.Collectors.toList());
            
        } catch (Exception e) {
            log.error("搜索单据类型选择项失败: searchText={}", searchText, e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 从外部系统获取单据类型
     */
    private List<SelectionOption> fetchFromExternalSystem(String systemCode) {
        try {
            List<BusinessTypeListVO> enableBusinessTypeListVOS = orderTypeConfigService.getOrderTypeListByOrderCategory(OrderTypeSelectDTO.builder()
                    .categoryCode(systemCode).showType(OrderTypeShowTypeEnum.SHOW_ALL.getCode()).build());

            // 转换数据格式 - 获取所有orderTypeListVOList下的单据列表
            List<SelectionOption> options = new ArrayList<>();
            
            if (enableBusinessTypeListVOS != null) {
                for (BusinessTypeListVO businessType : enableBusinessTypeListVOS) {
                    if (businessType.getOrderTypeListVOList() != null) {
                        for (BusinessTypeListVO.OrderTypeListVO orderType : businessType.getOrderTypeListVOList()) {
                            options.add(new SelectionOption(orderType.getOrderType(), orderType.getOrderTypeName()));
                        }
                    }
                }
            }
            
            log.info("Successfully fetched {} sale order types from external system", options.size());
            return options;
            
        } catch (Exception e) {
            log.error("Failed to fetch sale order types from external system: systemCode={}", systemCode, e);
            return Collections.emptyList();
        }
    }
}
