package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 物料搜索
 *
 * @author cwp
 * @date 2025/8/5
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class MaterialSearchHandler extends AbstractModelWebSearchHandler<MaterialEntity, MaterialFieldVO> {

    private final CommonQueryService commonQueryService;
    private final MaterialService materialService;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.MATERIAL;
    }

    @Override
    public WebPageResult<MaterialFieldVO> doWebSearchRead(QueryDTO<?> queryDTO) {
        Page<MaterialEntity> materialEntityPage = commonQueryService.queryByConditions(getModelName(), queryDTO,
                MaterialEntity.class);
        materialService.showName(materialEntityPage.getRecords());
        // 设置物料当前库存数量
        materialService.setMaterialStockQuantity(materialEntityPage.getRecords());
        WebPageResult<MaterialFieldVO> result = new WebPageResult<>();
        BeanUtils.copyProperties(materialEntityPage, result);
        return JacksonUtil.convertMyPage(result, MaterialFieldVO.class);
    }
}
