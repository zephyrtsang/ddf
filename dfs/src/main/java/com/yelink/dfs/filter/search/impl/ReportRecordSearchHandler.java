package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.open.v2.order.vo.ReportLineVO;
import com.yelink.dfs.open.v2.order.vo.ReporterRecordSumVO;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 报工记录
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ReportRecordSearchHandler extends AbstractModelWebSearchHandler<ReportLineEntity, ReportLineVO> {

    private final ReportLineService reportLineService;
    private final CommonQueryService commonQueryService;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.WORK_ORDER_REPORT;
    }

    @Override
    public WebPageResult<ReportLineVO> doWebSearchRead(QueryDTO<?> queryDTO) {
        List<String> queryAddition = queryDTO.getQueryAddition();
        queryAddition = CollectionUtils.isEmpty(queryAddition) ? new ArrayList<>() : queryAddition;
        Page<ReportLineEntity> page = commonQueryService.queryByConditions(getModelName(), queryDTO,
                ReportLineEntity.class);
        List<ReportLineEntity> records = page.getRecords();
        reportLineService.setAdditionInfo(records, queryAddition);
        WebPageResult<ReportLineVO> result = JacksonUtil.convertMyPage(page, ReportLineVO.class);
        // 计算统计数据
        if (queryAddition.contains("sum") && CollectionUtils.isNotEmpty(records)) {
            List<Integer> ids = records.stream().map(ReportLineEntity::getId).collect(Collectors.toList());
            QueryWrapper<ReportLineEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(ReportLineEntity::getId, ids);
            ReporterRecordSumVO sumVO = JacksonUtil.convertObject(reportLineService.getSumForReportLines(queryWrapper), ReporterRecordSumVO.class);
            result.setSum(sumVO);
        }
        return result;
    }

}
