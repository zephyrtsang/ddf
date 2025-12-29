package com.yelink.dfs.filter.selection.provider.workorder;

import com.yelink.dfs.entity.capacity.dto.ProductionBasicUnitSelectDTO;
import com.yelink.dfs.service.order.WorkOrderExtendService;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.filter.orm.metadata.SelectionOption;
import com.yelink.filter.orm.selection.DynamicSelectionProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 正在投产的生产基本单元动态选择提供器
 * 从系统获取层级结构的生产基本单元，重组成平铺结构
 * 展示形式：(制造单元) 具体的制造单元名称，(设备) 具体的设备名称，(班组) 具体的班组名称
 *
 * @author cwp
 * @date 2025/8/15
 */
@Slf4j
@Component("investProductBasicUnitsProvider")
@RequiredArgsConstructor
public class InvestProductBasicUnitProvider implements DynamicSelectionProvider {

    private final WorkOrderExtendService workOrderExtendService;

    @Override
    public List<SelectionOption> getSelectionOptions(Map<String, Object> parameters) {
        try {
            // 调用 workOrderExtendService.getBasicUnit() 获取层级结构数据
            ProductionBasicUnitSelectDTO selectDTO = new ProductionBasicUnitSelectDTO();
            // 可以根据 parameters 设置查询条件，这里暂时查询所有
            List<CommonType> hierarchicalUnits = workOrderExtendService.getBasicUnit(selectDTO);

            // 将层级结构转换为平铺结构
            return convertToFlatStructure(hierarchicalUnits);

        } catch (Exception e) {
            log.error("获取正在投产的生产基本单元选择项失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<SelectionOption> searchSelectionOptions(Map<String, Object> parameters, String searchText,
            Integer limit) {
        try {
            // 获取所有选项
            List<SelectionOption> allOptions = getSelectionOptions(parameters);

            // 如果没有搜索文本，返回所有选项（限制数量）
            if (StringUtils.isEmpty(searchText)) {
                return limitResults(allOptions, limit);
            }

            // 根据搜索文本过滤选项
            List<SelectionOption> filteredOptions = allOptions.stream()
                    .filter(option -> option.getLabel().toLowerCase().contains(searchText.toLowerCase()))
                    .collect(ArrayList::new, (list, item) -> list.add(item), ArrayList::addAll);

            return limitResults(filteredOptions, limit);

        } catch (Exception e) {
            log.error("搜索正在投产的生产基本单元选择项失败: searchText={}", searchText, e);
            return new ArrayList<>();
        }
    }

    /**
     * 限制结果数量
     */
    private List<SelectionOption> limitResults(List<SelectionOption> options, Integer limit) {
        if (limit == null || limit <= 0 || options.size() <= limit) {
            return options;
        }
        return options.subList(0, limit);
    }

    /**
     * 将层级结构的生产基本单元转换为平铺结构
     */
    private List<SelectionOption> convertToFlatStructure(List<CommonType> hierarchicalUnits) {
        List<SelectionOption> flatOptions = new ArrayList<>();

        if (CollectionUtils.isEmpty(hierarchicalUnits)) {
            return flatOptions;
        }

        for (CommonType workCenterType : hierarchicalUnits) {
            if (CollectionUtils.isEmpty(workCenterType.getList())) {
                continue;
            }

            // 根据工作中心类型确定显示标签
            String typeLabel = getTypeLabel(String.valueOf(workCenterType.getType()));
            if (StringUtils.isEmpty(typeLabel)) {
                continue;
            }

            // 处理该类型下的所有生产基本单元
            for (CommonType unit : workCenterType.getList()) {
                // 构造值：workCenterType + "_" + productionBasicUnitId
                String value = workCenterType.getType() + "_" + unit.getId();
                // 构造标签：(类型) 具体名称
                String label = "(" + typeLabel + ") " + unit.getName();
                flatOptions.add(new SelectionOption(value, label));
            }
        }

        return flatOptions;
    }

    /**
     * 根据工作中心类型获取显示标签
     */
    private String getTypeLabel(String workCenterType) {
        // 这些常量值需要与 WorkCenterTypeEnum 保持一致
        switch (workCenterType) {
            case "line":
                return "制造单元";
            case "device":
                return "设备";
            case "team":
                return "班组";
            default:
                log.warn("未知的工作中心类型: {}", workCenterType);
                return null;
        }
    }
}
