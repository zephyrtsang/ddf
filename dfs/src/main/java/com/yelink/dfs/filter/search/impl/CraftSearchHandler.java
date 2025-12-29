package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.open.v2.craft.vo.CraftDetailVO;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 工艺搜索
 *
 * @author cwp
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class CraftSearchHandler extends AbstractModelWebSearchHandler<CraftEntity, CraftDetailVO> {
    
    private final CommonQueryService commonQueryService;
    private final CraftService craftService;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.CRAFT;
    }
    
    @Override
    public WebPageResult<CraftDetailVO> doWebSearchRead(QueryDTO<?> queryDTO) {
        Page<CraftEntity> originPage = getOriginPage(queryDTO);
        craftService.setMaterialInfo(originPage.getRecords());
        craftService.showName(originPage.getRecords());
        return JacksonUtil.convertMyPage(originPage, CraftDetailVO.class);
    }

    public Page<CraftEntity> getOriginPage(QueryDTO<?> queryDTO) {
        addCondition(queryDTO);
        return commonQueryService.queryByConditions(getModelName(), queryDTO,
                CraftEntity.class);
    }

    @SuppressWarnings("unchecked")
    private static void addCondition(QueryDTO<?> queryDTO) {
        QueryDTO.QueryCriteriaDTO filter = new QueryDTO.QueryCriteriaDTO();
        filter.setField("isTemplate");
        filter.setLogic("and");
        filter.setOperator("=");
        filter.setValue(false);
        List filters = queryDTO.getFilter();
        if(filters == null) {
            filters = new ArrayList<>();
            queryDTO.setFilter(filters);
        }
        ((List<QueryDTO.QueryCriteriaDTO>) filters).add(filter);
    }
}
