package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.order.dto.WorkOrderMaterialListPageDTO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListVO;
import com.yelink.dfs.service.order.WorkOrderMaterialListEnrichmentService;
import com.yelink.dfs.service.order.WorkOrderMaterialListService;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 生产工单用料清单搜索处理器
 * <p>
 * 负责处理生产工单用料清单的查询，支持按需加载附加信息：
 * - relatedMaterialList: 关联的物料列表
 * - sum: 统计汇总信息
 *
 * @author AI Assistant
 * @date 2025/8/26
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class WorkOrderMaterialListSearchHandler extends AbstractModelWebSearchHandler<WorkOrderMaterialListEntity, WorkOrderMaterialListVO> {

    private final CommonQueryService commonQueryService;
    private final WorkOrderMaterialListService workOrderMaterialListService;
    private final WorkOrderMaterialListEnrichmentService workOrderMaterialListEnrichmentService;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.WORK_ORDER_MATERIAL_LIST;
    }

    @Override
    public WebPageResult<WorkOrderMaterialListVO> doWebSearchRead(QueryDTO<?> queryDTO) {
        // 步骤1：执行分页查询
        Page<WorkOrderMaterialListEntity> entityPage = commonQueryService.queryByConditions(getModelName(), queryDTO, WorkOrderMaterialListEntity.class);

        List<String> queryAddition = queryDTO.getQueryAddition();
        List<WorkOrderMaterialListEntity> records = entityPage.getRecords();

        if (CollectionUtils.isEmpty(records)) {
            return createEmptyResult(entityPage);
        }

        // 步骤2：设置基础显示名称
        workOrderMaterialListService.setNameForList(records);

        // 步骤3：设置附加信息（根据 queryAddition 参数）
        workOrderMaterialListEnrichmentService.setAdditionInfo(records, queryAddition);

        // 步骤4：Entity 转换为 VO
        List<WorkOrderMaterialListVO> voList = JacksonUtil.convertArray(records, WorkOrderMaterialListVO.class);

        // 步骤5：构建分页结果
        WebPageResult<WorkOrderMaterialListVO> result = new WebPageResult<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        result.setRecords(voList);

        // 步骤6：计算统计数据（如果需要）
        if (queryAddition.contains(QueryConstants.AdditionKeys.SUM)) {
            WorkOrderMaterialListPageDTO statisticsResult = workOrderMaterialListEnrichmentService.calculateStatistics(records);
            result.setSum(statisticsResult);
        }

        return result;
    }

    /**
     * 创建空结果
     */
    private WebPageResult<WorkOrderMaterialListVO> createEmptyResult(Page<WorkOrderMaterialListEntity> page) {
        return new WebPageResult<>(page.getCurrent(), page.getSize(), page.getTotal());
    }
}
