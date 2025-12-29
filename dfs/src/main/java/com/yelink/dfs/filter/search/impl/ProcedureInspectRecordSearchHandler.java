package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.product.ProcedureInspectRecordEntity;
import com.yelink.dfs.open.v2.procedure.vo.ProcedureInspectRecordVO;
import com.yelink.dfs.service.product.ProcedureInspectRecordService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 工序检验记录
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ProcedureInspectRecordSearchHandler extends AbstractModelWebSearchHandler<ProcedureInspectRecordEntity, ProcedureInspectRecordVO> {

    private final ProcedureInspectRecordService procedureInspectRecordService;
    private final CommonQueryService commonQueryService;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.PROCEDURE_INSPECT_RECORD;
    }

    @Override
    public WebPageResult<ProcedureInspectRecordVO> doWebSearchRead(QueryDTO<?> queryDTO) {
        List<String> queryAddition = queryDTO.getQueryAddition();
        queryAddition = CollectionUtils.isEmpty(queryAddition) ? new ArrayList<>() : queryAddition;
        Page<ProcedureInspectRecordEntity> page = commonQueryService.queryByConditions(getModelName(), queryDTO,
                ProcedureInspectRecordEntity.class);
        procedureInspectRecordService.showName(page.getRecords(), queryAddition);
        return JacksonUtil.convertMyPage(page, ProcedureInspectRecordVO.class);
    }

}
