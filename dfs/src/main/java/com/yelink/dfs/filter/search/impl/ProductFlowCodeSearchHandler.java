package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.open.v2.code.vo.ProductFlowCodeVO;
import com.yelink.dfs.service.code.ProductFlowCodeService;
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
public class ProductFlowCodeSearchHandler extends AbstractModelWebSearchHandler<ProductFlowCodeEntity, ProductFlowCodeVO> {

    private final ProductFlowCodeService productFlowCodeService;
    private final CommonQueryService commonQueryService;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.PRODUCT_FLOW_CODE;
    }

    @Override
    public WebPageResult<ProductFlowCodeVO> doWebSearchRead(QueryDTO<?> queryDTO) {
        List<String> queryAddition = queryDTO.getQueryAddition();
        queryAddition = CollectionUtils.isEmpty(queryAddition) ? new ArrayList<>() : queryAddition;
        Page<ProductFlowCodeEntity> page = commonQueryService.queryByConditions(getModelName(), queryDTO,
                ProductFlowCodeEntity.class);
        productFlowCodeService.batchShowStateAndName(page.getRecords(), queryAddition);
        return JacksonUtil.convertMyPage(page, ProductFlowCodeVO.class);
    }

}
