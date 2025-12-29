package com.yelink.dfs.filter.selection.provider.material;

import com.yelink.dfs.service.product.MaterialService;
import com.yelink.filter.orm.metadata.SelectionOption;
import com.yelink.filter.orm.selection.DynamicSelectionProvider;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 物料类型动态选择提供器 从系统获取物料类型列表
 *
 * @author cwp
 * @date 2025/8/15
 */
@Slf4j
@Component("materialTypeProvider")
@RequiredArgsConstructor
public class MaterialTypeProvider implements DynamicSelectionProvider {

    private final MaterialService materialService;

    @Override
    public List<SelectionOption> getSelectionOptions(Map<String, Object> parameters) {
        try {
            // 调用MaterialService获取物料类型
            return fetchMaterialTypes();

        } catch (Exception e) {
            log.error("获取物料类型选择项失败", e);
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
                    .filter(option -> option.getLabel().toLowerCase().contains(searchLower))
                    .limit(limit != null ? limit : 20)
                    .collect(java.util.stream.Collectors.toList());

        } catch (Exception e) {
            log.error("搜索物料类型选择项失败: searchText={}", searchText, e);
            return new ArrayList<>();
        }
    }

    /**
     * 从系统获取物料类型
     */
    private List<SelectionOption> fetchMaterialTypes() {
        try {
            List<DictEntity> materialTypes = materialService.getMaterialType();

            // 转换数据格式
            List<SelectionOption> options = new ArrayList<>();

            if (materialTypes != null) {
                for (DictEntity materialType : materialTypes) {
                    // 使用ID作为value，名称作为label
                    options.add(new SelectionOption(materialType.getName(), materialType.getName()));
                }
            }

            log.info("Successfully fetched {} material types from system", options.size());
            return options;

        } catch (Exception e) {
            log.error("Failed to fetch material types from system", e);
            return new ArrayList<>();
        }
    }
}
