package com.yelink.dfs.filter.selection.provider;

import com.yelink.dfs.service.common.config.OrderPushDownConfigService;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownIdentifierStateEnum;
import com.yelink.dfscommon.dto.common.config.PushDownFullPathCodeDTO;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigEntity;
import com.yelink.filter.orm.metadata.SelectionOption;
import com.yelink.filter.orm.selection.DynamicSelectionProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 下推标识动态选择提供器 从外部系统获取状态标识列表
 *
 * @author cwp
 * @date 2025/8/15
 */
@Slf4j
@Component("pushDownIdentifierProvider")
@RequiredArgsConstructor
public class PushdownIdentifierProvider implements DynamicSelectionProvider {
    
    private final OrderPushDownConfigService orderPushDownConfigService;
    
    @Override
    public List<SelectionOption> getSelectionOptions(Map<String, Object> parameters) {
        try {
            // 从参数中获取必要的信息
            String categoryCode = (String) parameters.get("categoryCode");
            if (categoryCode == null) {
                return new ArrayList<>();
            }
            // 调用外部系统接口获取状态标识
            List<SelectionOption> options = fetchFromExternalSystem(categoryCode);
            return options;
            
        } catch (Exception e) {
            log.error("获取状态标识选择项失败", e);
            return new ArrayList<>();
        }
      
    }
    
    private List<SelectionOption> fetchFromExternalSystem(String categoryCode) {
        PushDownFullPathCodeDTO build = PushDownFullPathCodeDTO.builder()
                .fullPathCode(categoryCode)
                .isHideClosePushDownOrder(true)
                .build();
        List<OrderPushDownConfigEntity> configs = orderPushDownConfigService.getTreeByFullPathCode(build);

        if (CollectionUtils.isEmpty(configs)) {
            return new ArrayList<>();
        }
        
        List<SelectionOption> options = new ArrayList<>();
        
        // 遍历配置数据，获取上游单据信息
        for (OrderPushDownConfigEntity config : configs) {
            String upstreamTypeCode = config.getTypeCode();
            if (StringUtils.isBlank(upstreamTypeCode)) {
                continue;
            }
            
            // 遍历每个上游单据的子节点（下游单据）
            List<OrderPushDownConfigEntity> children = config.getChildren();
            if (CollectionUtils.isNotEmpty(children)) {
                for (OrderPushDownConfigEntity child : children) {
                    String downstreamCode = child.getCode();
                    String downstreamName = child.getName();
                    if (StringUtils.isBlank(downstreamCode)) {
                        continue;
                    }
                    
                    // 为每种下推状态生成选择项
                    for (PushDownIdentifierStateEnum stateEnum : PushDownIdentifierStateEnum.values()) {
                        String identifier = upstreamTypeCode + "." + downstreamCode + "." + stateEnum.getCode();
                        String label = stateEnum.getName() + "-" + downstreamName;
                        options.add(new SelectionOption(identifier, label));
                    }
                }
            }
        }
        
        return options;
    }
    
}
