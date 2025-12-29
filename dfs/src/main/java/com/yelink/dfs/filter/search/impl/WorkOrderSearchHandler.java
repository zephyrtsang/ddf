package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderPageDTO;
import com.yelink.dfs.open.v2.order.service.WorkOrderOpenService;
import com.yelink.dfs.open.v2.order.vo.WorkOrderDetailVO;
import com.yelink.dfs.service.order.IsolationService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfscommon.common.unit.UnitUtil;
import com.yelink.dfscommon.dto.IsolationDTO;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.orm.search.processor.SpecialFieldProcessor;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 生产工单增强Web搜索读取处理器
 * <p>
 * 基于WorkOrderQueryService的逻辑，支持返回WorkOrderEntity实体类型 支持附加信息设置，如物料、附件、合同等
 * <p>
 * 支持的 queryAddition 参数：
 * <ul>
 *   <li>materialFields - 查询关联物料信息</li>
 *   <li>file - 查询关联的附件信息</li>
 *   <li>craftProcedure - 查询关联的工艺工序信息</li>
 *   <li>workCenter - 查询关联的工作中心</li>
 *   <li>relatedResources - 查询关联资源信息</li>
 *   <li>productBasicUnitInvestRecord - 查询生产基本单元投产记录信息</li>
 *   <li>packageScheme - 查询关联的包装方案信息</li>
 *   <li>workOrderHours - 查询工单相关工时信息</li>
 *   <li>projectContractInfo - 查询关联的项目合同信息</li>
 *   <li>workOrderInvestCheckResult - 查询投产检查结果信息</li>
 *   <li>batch - 查询批次相关信息</li>
 *   <li>maintain - 查询关联的维修信息</li>
 *   <li>workOrderPlan - 查询工单计划信息</li>
 *   <li>directAccess - 查询直通信息</li>
 *   <li>sum - 设置统计分析信息</li>
 * </ul>
 *
 * @author cwp
 * @date 2025/8/22
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class WorkOrderSearchHandler extends AbstractModelWebSearchHandler<WorkOrderEntity, WorkOrderDetailVO> {

    private final WorkOrderOpenService workOrderOpenService;
    private final CommonQueryService commonQueryService;
    private final IsolationService isolationService;
    private final UserAuthenService userAuthenService;
    private final WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;

    /**
     * 默认数值常量
     */
    private static final Double DEFAULT_ZERO_VALUE = 0.0;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.WORK_ORDER;
    }

    @Override
    public WebPageResult<WorkOrderDetailVO> doWebSearchRead(QueryDTO<?> queryDTO) {
        List<String> queryAddition = queryDTO.getQueryAddition();

        // 数据隔离，在查询前添加过滤条件
        addDataIsolationCondition(queryDTO);

        Page<WorkOrderEntity> workOrderEntityPage = commonQueryService.queryByConditions(getModelName(), queryDTO,
                WorkOrderEntity.class);

        // 转换为WebPageResult
        WebPageResult<WorkOrderEntity> result = new WebPageResult<>();
        BeanUtils.copyProperties(workOrderEntityPage, result);
        // 查询相关数量的总数

        WebPageResult<WorkOrderDetailVO> convertResult = new WebPageResult<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<WorkOrderDetailVO> workOrderDetailVOS = new ArrayList<>();
        if (queryAddition.contains("onlySimpleWorkOrderData")) {
            workOrderDetailVOS = JacksonUtil.convertArray(workOrderEntityPage.getRecords(), WorkOrderDetailVO.class);
        } else {
            // 设置工单的附加信息并转换数据
            workOrderDetailVOS = workOrderOpenService.getWorkOrderDetailVOS(queryAddition, result.getRecords());
            if (queryAddition.contains("sum")) {
                WorkOrderPageDTO workOrderPageDTO = calculateStatistics(workOrderDetailVOS);
                convertResult.setSum(workOrderPageDTO);
            }
        }
        convertResult.setRecords(workOrderDetailVOS);
        UnitUtil.formatObj(workOrderDetailVOS);
        return convertResult;
    }

    /**
     * 添加数据隔离条件到查询过滤器
     * 参考 IsolationServiceImpl.dataIsolation 的实现逻辑
     * 支持工作中心级别和生产基本单元级别的权限隔离
     *
     * @param queryDTO 查询DTO
     */
    @SuppressWarnings("unchecked")
    private void addDataIsolationCondition(QueryDTO<?> queryDTO) {
        try {
            // 获取当前用户名
            String username = userAuthenService.getUsername();
            if (StringUtils.isBlank(username)) {
                log.warn("无法获取当前用户名，跳过数据隔离");
                return;
            }

            // 获取用户的隔离信息
            IsolationDTO isolationDTO = isolationService.getIsolationDTO(username);

            // 如果用户有全部工作中心权限，不需要添加过滤条件
            if (Boolean.TRUE.equals(isolationDTO.getAllWorkCenter())) {
                log.debug("用户 {} 拥有全部工作中心权限，跳过数据隔离", username);
                return;
            }

            List<String> isolationIds = isolationDTO.getIsolationIds();

            // 如果没有任何权限，添加一个永远为假的条件
            if (CollectionUtils.isEmpty(isolationIds)) {
                log.warn("用户 {} 没有任何工作中心权限，将返回空结果", username);
                addFalseCondition(queryDTO);
                return;
            }

            // 生产基本单元精准隔离或工作中心下生产基本单元为空的（生产基本单元为空时， isolationId = workCenterId）
            // 工单对应多个生产基本单元处理
            List<WorkOrderBasicUnitRelationEntity> relations = workOrderBasicUnitRelationService.lambdaQuery()
                    .in(WorkOrderBasicUnitRelationEntity::getIsolationId, isolationIds)
                    .list();

            boolean hasFirstCondition = !CollectionUtils.isEmpty(isolationDTO.getWorkCenterIds());
            boolean hasSecondCondition = !CollectionUtils.isEmpty(relations);

            if (!hasFirstCondition && !hasSecondCondition) {
                // 如果两个条件都不满足，添加一个永远为假的条件
                log.warn("用户 {} 没有匹配的工作中心或生产基本单元权限，将返回空结果", username);
                addFalseCondition(queryDTO);
                return;
            }

            List filters = queryDTO.getFilter();
            if (filters == null) {
                filters = new ArrayList<>();
                queryDTO.setFilter(filters);
            }

            // 构建复合条件: (isolationId in workCenterIds) OR (workOrderNumber in workOrderNumbers)
            // 只有两个条件都存在时才需要括号
            if (hasFirstCondition && hasSecondCondition) {
                // 条件1: isolationId in workCenterIds (工作中心级别的隔离)
                QueryDTO.QueryCriteriaDTO filter1 = new QueryDTO.QueryCriteriaDTO();
                filter1.setField("isolationId");
                filter1.setOperator(QueryDTO.OPERATOR_IN);
                filter1.setValue(isolationDTO.getWorkCenterIds());
                filter1.setLogic(QueryDTO.LOGIC_OR);
                filter1.setGroup(QueryDTO.GROUP_START); // 左括号
                ((List<QueryDTO.QueryCriteriaDTO>) filters).add(filter1);

                // 条件2: workOrderNumber in workOrderNumbers (生产基本单元级别的隔离)
                List<String> workOrderNumbers = relations.stream()
                        .map(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber)
                        .collect(Collectors.toList());
                QueryDTO.QueryCriteriaDTO filter2 = new QueryDTO.QueryCriteriaDTO();
                filter2.setField("workOrderNumber");
                filter2.setOperator(QueryDTO.OPERATOR_IN);
                filter2.setValue(workOrderNumbers);
                filter2.setLogic(QueryDTO.LOGIC_AND);
                filter2.setGroup(QueryDTO.GROUP_END); // 右括号
                ((List<QueryDTO.QueryCriteriaDTO>) filters).add(filter2);
            } else if (hasFirstCondition) {
                // 只有条件1: isolationId in workCenterIds
                QueryDTO.QueryCriteriaDTO filter1 = new QueryDTO.QueryCriteriaDTO();
                filter1.setField("isolationId");
                filter1.setOperator(QueryDTO.OPERATOR_IN);
                filter1.setValue(isolationDTO.getWorkCenterIds());
                filter1.setLogic(QueryDTO.LOGIC_AND);
                ((List<QueryDTO.QueryCriteriaDTO>) filters).add(filter1);
            } else if (hasSecondCondition) {
                // 只有条件2: workOrderNumber in workOrderNumbers
                List<String> workOrderNumbers = relations.stream()
                        .map(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber)
                        .collect(Collectors.toList());
                QueryDTO.QueryCriteriaDTO filter2 = new QueryDTO.QueryCriteriaDTO();
                filter2.setField("workOrderNumber");
                filter2.setOperator(QueryDTO.OPERATOR_IN);
                filter2.setValue(workOrderNumbers);
                filter2.setLogic(QueryDTO.LOGIC_AND);
                ((List<QueryDTO.QueryCriteriaDTO>) filters).add(filter2);
            }

            log.debug("数据隔离条件已添加，用户: {}, workCenterIds: {}, 关联工单数: {}",
                    username, isolationDTO.getWorkCenterIds(), hasSecondCondition ? relations.size() : 0);

        } catch (Exception e) {
            log.error("添加数据隔离条件时发生异常，为安全起见添加假条件", e);
            // 发生异常时，为了安全起见，添加一个永远为假的条件
            addFalseCondition(queryDTO);
        }
    }

    /**
     * 添加一个永远为假的条件，使查询返回空结果
     *
     * @param queryDTO 查询DTO
     */
    @SuppressWarnings("unchecked")
    private void addFalseCondition(QueryDTO<?> queryDTO) {
        QueryDTO.QueryCriteriaDTO filter = new QueryDTO.QueryCriteriaDTO();
        filter.setField("workOrderId");
        filter.setLogic(QueryDTO.LOGIC_AND);
        filter.setOperator(QueryDTO.OPERATOR_EQUAL);
        filter.setValue(-1); // 假设ID不会是-1，这样就不会查到任何数据

        List filters = queryDTO.getFilter();
        if (filters == null) {
            filters = new ArrayList<>();
            queryDTO.setFilter(filters);
        }
        ((List<QueryDTO.QueryCriteriaDTO>) filters).add(filter);
    }

    public WorkOrderPageDTO calculateStatistics(List<WorkOrderDetailVO> workOrderDetailVOS) {
        if (CollectionUtils.isEmpty(workOrderDetailVOS)) {
            return WorkOrderPageDTO.builder()
                    .planQuantity(DEFAULT_ZERO_VALUE)
                    .finishCount(DEFAULT_ZERO_VALUE)
                    .inStockCount(DEFAULT_ZERO_VALUE)
                    .circulationDuration(DEFAULT_ZERO_VALUE)
                    .actualWorkingHours(DEFAULT_ZERO_VALUE)
                    .inputCount(DEFAULT_ZERO_VALUE)
                    .build();
        }

        // 计划数量
        double planQuantity = workOrderDetailVOS.stream()
                .mapToDouble(record -> record.getPlanQuantity() != null ? record.getPlanQuantity().doubleValue() : DEFAULT_ZERO_VALUE)
                .sum();

        // 完成数量
        double finishCount = workOrderDetailVOS.stream()
                .mapToDouble(record -> record.getFinishCount() != null ? record.getFinishCount().doubleValue() : DEFAULT_ZERO_VALUE)
                .sum();

        // 入库数量
        double inStockCount = workOrderDetailVOS.stream()
                .mapToDouble(record -> record.getInStockCount() != null ? record.getInStockCount().doubleValue() : DEFAULT_ZERO_VALUE)
                .sum();

        // 流转时长
        double circulationDuration = workOrderDetailVOS.stream()
                .mapToDouble(record -> record.getCirculationDuration() != null ? record.getCirculationDuration().doubleValue() : DEFAULT_ZERO_VALUE)
                .sum();

        // 实际工时
        double actualWorkingHours = workOrderDetailVOS.stream()
                .filter(o -> Objects.nonNull(o.getWorkOrderHours()))
                .mapToDouble(record -> record.getWorkOrderHours().getActualWorkingHours() != null ? record.getWorkOrderHours().getActualWorkingHours().doubleValue() : DEFAULT_ZERO_VALUE)
                .sum();

        // 投入数量
        double inputCount = workOrderDetailVOS.stream()
                .mapToDouble(record -> record.getInputTotal() != null ? record.getInputTotal().doubleValue() : DEFAULT_ZERO_VALUE)
                .sum();

        return WorkOrderPageDTO.builder()
                .planQuantity(planQuantity)
                .finishCount(finishCount)
                .inStockCount(inStockCount)
                .circulationDuration(circulationDuration)
                .actualWorkingHours(actualWorkingHours)
                .inputCount(inputCount)
                .build();
    }

}
