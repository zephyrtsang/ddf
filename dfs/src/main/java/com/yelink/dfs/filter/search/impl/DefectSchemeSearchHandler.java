package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.defect.DefectSchemeEntity;
import com.yelink.dfs.service.defect.DefectSchemeService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.vo.DefectSchemeVO;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 质检方案
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class DefectSchemeSearchHandler extends AbstractModelWebSearchHandler<DefectSchemeEntity, DefectSchemeVO> {

    private final DefectSchemeService defectSchemeService;
    private final CommonQueryService commonQueryService;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.DEFECT_SCHEME;
    }

    @Override
    public WebPageResult<DefectSchemeVO> doWebSearchRead(QueryDTO<?> queryDTO) {
        List<String> queryAddition = queryDTO.getQueryAddition();
        Page<DefectSchemeEntity> page = commonQueryService.queryByConditions(getModelName(), queryDTO,
                DefectSchemeEntity.class);
        List<DefectSchemeEntity> records = page.getRecords();
        defectSchemeService.setNameByList(records);
        defectSchemeService.setAdditionInfo(records, queryAddition);
        return JacksonUtil.convertMyPage(page, DefectSchemeVO.class);
    }

}
