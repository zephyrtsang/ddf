package com.yelink.dfs.filter.selection.provider;

import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.service.model.ModelService;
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
 * 模型类型动态选择提供器 从外部系统获取模型类型列表
 *
 * @author cwp
 * @date 2025/8/15
 */
@Slf4j
@Component("modelProvider")
@RequiredArgsConstructor
public class ModelProvider implements DynamicSelectionProvider {

    private final ModelService modelService;

    @Override
    public List<SelectionOption> getSelectionOptions(Map<String, Object> parameters) {
        try {
            // 从参数中获取必要的信息
            String type = (String) parameters.get("type");

            // 调用外部系统接口获取模型类型
            return fetchFromExternalSystem(type);

        } catch (Exception e) {
            log.error("获取模型类型选择项失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 从外部系统获取模型类型
     */
    private List<SelectionOption> fetchFromExternalSystem(String type) {
        try {
            Map<Integer, String> map = modelService.lambdaQuery()
                    .eq(ModelEntity::getType, type)
                    .list()
                    .stream().collect(Collectors.toMap(ModelEntity::getId, ModelEntity::getName));
            List<SelectionOption> options = new ArrayList<>();

            map.forEach((k, v) -> {
                options.add(new SelectionOption(k.toString(), v));
            });
            return options;
        } catch (Exception e) {
            log.error("Failed to fetch external system: type={}", type, e);
            return Collections.emptyList();
        }
    }
}
