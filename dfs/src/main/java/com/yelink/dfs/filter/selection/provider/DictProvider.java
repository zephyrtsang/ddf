package com.yelink.dfs.filter.selection.provider;

import com.yelink.dfs.service.common.DictService;
import com.yelink.dfscommon.entity.dfs.DictEntity;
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
 * 字典表类型动态选择提供器 从外部系统获取字典表类型列表
 *
 * @author cwp
 * @date 2025/8/15
 */
@Slf4j
@Component("dictProvider")
@RequiredArgsConstructor
public class DictProvider implements DynamicSelectionProvider {

    private final DictService dictService;

    @Override
    public List<SelectionOption> getSelectionOptions(Map<String, Object> parameters) {
        try {
            // 从参数中获取必要的信息
            String type = (String) parameters.get("type");

            // 调用外部系统接口获取字典表类型
            return fetchFromExternalSystem(type);

        } catch (Exception e) {
            log.error("获取字典表类型选择项失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 从外部系统获取字典表类型
     */
    private List<SelectionOption> fetchFromExternalSystem(String type) {
        try {
            Map<String, String> map = dictService.lambdaQuery()
                    .eq(DictEntity::getType, type)
                    .list()
                    .stream().collect(Collectors.toMap(DictEntity::getCode, DictEntity::getName));
            List<SelectionOption> options = new ArrayList<>();

            map.forEach((k, v) -> {
                options.add(new SelectionOption(k, v));
            });
            return options;
        } catch (Exception e) {
            log.error("Failed to fetch external system: type={}", type, e);
            return Collections.emptyList();
        }
    }
}
