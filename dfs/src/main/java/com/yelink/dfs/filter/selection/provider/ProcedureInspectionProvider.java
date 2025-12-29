package com.yelink.dfs.filter.selection.provider;

import com.yelink.dfs.entity.product.ProcedureInspectionEntity;
import com.yelink.dfs.service.product.ProcedureInspectionService;
import com.yelink.filter.orm.metadata.SelectionOption;
import com.yelink.filter.orm.selection.DynamicSelectionProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 工序检验项动态选择提供器 从外部系统获取工序检验项列表
 *
 * @author cwp
 * @date 2025/8/15
 */
@Slf4j
@Component("procedureInspectionProvider")
@RequiredArgsConstructor
public class ProcedureInspectionProvider implements DynamicSelectionProvider {

    private final ProcedureInspectionService procedureInspectionService;

    @Override
    public List<SelectionOption> getSelectionOptions(Map<String, Object> parameters) {
        try {
            // 从参数中获取必要的信息
            //String categoryCode = (String) parameters.get("categoryCode");

            // 调用外部系统接口获取工序检验项
            return fetchFromExternalSystem();

        } catch (Exception e) {
            log.error("获取工序检验项选择项失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 从外部系统获取工序检验项
     */
    private List<SelectionOption> fetchFromExternalSystem() {
        Map<String, String> map = procedureInspectionService.list().stream().collect(Collectors.toMap(ProcedureInspectionEntity::getInspectionCode, ProcedureInspectionEntity::getInspectionName));
        List<SelectionOption> options = new ArrayList<>();

        map.forEach((k, v) -> {
            options.add(new SelectionOption(k, v));
        });
        return options;
    }
}
