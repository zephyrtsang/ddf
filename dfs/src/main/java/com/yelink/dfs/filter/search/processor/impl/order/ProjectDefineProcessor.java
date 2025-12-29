package com.yelink.dfs.filter.search.processor.impl.order;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.service.receipt.ReceiptProjectContractService;
import com.yelink.dfscommon.constant.pms.ReceiptTypePMSEnum;
import com.yelink.dfscommon.dto.pms.ProjectOrderSelect2DTO;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.orm.search.processor.SpecialFieldProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 项目合同字段处理器
 * 处理工单模型中的项目定义名称字段，根据项目合同关联表查询相关工单号
 *
 * @author cwp
 * @date 2025/8/20
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ProjectDefineProcessor implements SpecialFieldProcessor {

    private static final String FIELD_NAME = "projectDefineName";

    private final ReceiptProjectContractService receiptProjectContractService;

    @Override
    public boolean supports(String fieldName) {
        return FIELD_NAME.equals(fieldName);
    }

    @Override
    public boolean supports(String modelName, String fieldName) {
        // 支持工单模型的项目定义名称字段
        return fieldName.contains(FIELD_NAME) &&
                (modelName == null
                        || QueryConstants.ModelNames.WORK_ORDER.equals(modelName)
                        || QueryConstants.ModelNames.WORK_ORDER_REPORT.equals(modelName)
                );
    }

    @Override
    public ProcessResult process(QueryDTO.QueryCriteriaDTO criteria, List<QueryDTO.QueryCriteriaDTO> allFilters) {
        try {
            Object value = criteria.getValue();
            String operator = criteria.getOperator();

            // 对于 "is_not_blank" 操作符，处理逻辑不同
            if ("is_not_blank".equals(operator)) {
                return processIsNotBlankOperator();
            }

            // 对于其他操作符，保持原有的空值检查逻辑
            if (value == null) {
                log.warn("项目定义名称筛选条件值为空");
                return new ProcessResult(true);
            }

            String projectDefineName = value.toString().trim();
            if (StringUtils.isEmpty(projectDefineName)) {
                log.warn("项目定义名称筛选条件值为空字符串");
                return new ProcessResult(true);
            }

            // 根据项目定义名称查询关联的工单号列表
            List<String> workOrderNumbers = queryWorkOrderNumbersByProjectName(projectDefineName);

            List<QueryDTO.QueryCriteriaDTO> newFilters = new ArrayList<>();

            if (CollectionUtils.isEmpty(workOrderNumbers)) {
                // 如果没有找到任何关联的工单，构造一个永远不匹配的条件
                QueryDTO.QueryCriteriaDTO emptyFilter = new QueryDTO.QueryCriteriaDTO();
                emptyFilter.setField("workOrderNumber");
                emptyFilter.setOperator("is null");
                emptyFilter.setValue(null);
                emptyFilter.setLogic("and");
                newFilters.add(emptyFilter);
            } else {
                // 使用 IN 逻辑包含关联的工单号
                QueryDTO.QueryCriteriaDTO includeFilter = new QueryDTO.QueryCriteriaDTO();
                includeFilter.setField("workOrderNumber");
                includeFilter.setOperator("in");
                includeFilter.setValue(workOrderNumbers);
                includeFilter.setLogic("and");
                newFilters.add(includeFilter);
            }

            return new ProcessResult(true, newFilters);

        } catch (Exception e) {
            log.error("处理项目定义名称筛选条件时发生异常", e);
            return new ProcessResult(true); // 移除有问题的条件
        }
    }

    /**
     * 处理 "is_not_blank" 操作符
     * 查询所有有项目定义名称关联的工单（即项目定义名称不为空的工单）
     *
     * @return 处理结果
     */
    private ProcessResult processIsNotBlankOperator() {
        try {
            // 查询所有有项目定义名称关联的工单号列表
            List<String> workOrderNumbers = queryAllWorkOrderNumbersWithProject();

            List<QueryDTO.QueryCriteriaDTO> newFilters = new ArrayList<>();

            if (CollectionUtils.isEmpty(workOrderNumbers)) {
                // 如果没有找到任何关联的工单，构造一个永远不匹配的条件
                QueryDTO.QueryCriteriaDTO emptyFilter = new QueryDTO.QueryCriteriaDTO();
                emptyFilter.setField("workOrderNumber");
                emptyFilter.setOperator("is null");
                emptyFilter.setValue(null);
                emptyFilter.setLogic("and");
                newFilters.add(emptyFilter);
            } else {
                // 使用 IN 逻辑包含关联的工单号
                QueryDTO.QueryCriteriaDTO includeFilter = new QueryDTO.QueryCriteriaDTO();
                includeFilter.setField("workOrderNumber");
                includeFilter.setOperator("in");
                includeFilter.setValue(workOrderNumbers);
                includeFilter.setLogic("and");
                newFilters.add(includeFilter);
            }

            return new ProcessResult(true, newFilters);

        } catch (Exception e) {
            log.error("处理 is_not_blank 操作符时发生异常", e);
            return new ProcessResult(true); // 移除有问题的条件
        }
    }

    /**
     * 查询所有有项目定义名称关联的工单号列表
     *
     * @return 关联的工单号列表
     */
    private List<String> queryAllWorkOrderNumbersWithProject() {
        try {
            // 构造查询DTO，设置关联类型为生产工单，不指定具体的项目定义名称
            ProjectOrderSelect2DTO projectOrderSelect2DTO = ProjectOrderSelect2DTO.builder()
                    .relationType(ReceiptTypePMSEnum.PRUDUCT_WORK_ORDER.getCode())
                    // 不设置 projectDefineName，查询所有有项目关联的工单
                    .build();

            // 调用服务查询关联的工单号列表
            List<String> workOrderNumbers = receiptProjectContractService.getListByProject(projectOrderSelect2DTO);

            if (CollectionUtils.isEmpty(workOrderNumbers)) {
                log.info("未找到任何有项目定义名称关联的工单");
                return new ArrayList<>();
            }

            log.debug("找到 {} 个有项目定义名称关联的工单", workOrderNumbers.size());
            return workOrderNumbers;

        } catch (Exception e) {
            log.error("查询所有有项目定义名称关联的工单时发生异常", e);
            return new ArrayList<>();
        }
    }

    /**
     * 根据项目定义名称查询关联的工单号列表
     *
     * @param projectDefineName 项目定义名称
     * @return 关联的工单号列表
     */
    private List<String> queryWorkOrderNumbersByProjectName(String projectDefineName) {
        try {
            // 构造查询DTO，设置关联类型为生产工单
            ProjectOrderSelect2DTO projectOrderSelect2DTO = ProjectOrderSelect2DTO.builder()
                    .relationType(ReceiptTypePMSEnum.PRUDUCT_WORK_ORDER.getCode())
                    .projectDefineName(projectDefineName)
                    .build();

            // 调用服务查询关联的工单号列表
            List<String> workOrderNumbers = receiptProjectContractService.getListByProject(projectOrderSelect2DTO);

            if (CollectionUtils.isEmpty(workOrderNumbers)) {
                log.info("根据项目定义名称 '{}' 未找到关联的工单", projectDefineName);
                return new ArrayList<>();
            }

            log.debug("根据项目定义名称 '{}' 找到 {} 个关联工单", projectDefineName, workOrderNumbers.size());
            return workOrderNumbers;

        } catch (Exception e) {
            log.error("根据项目定义名称查询关联工单时发生异常: projectDefineName={}", projectDefineName, e);
            return new ArrayList<>();
        }
    }
}
