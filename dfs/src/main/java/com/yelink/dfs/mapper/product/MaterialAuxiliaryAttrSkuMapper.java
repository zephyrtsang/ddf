package com.yelink.dfs.mapper.product;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrSkuEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * MaterialAuxiliaryAttrSkuMapper
 *
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@Repository
public interface MaterialAuxiliaryAttrSkuMapper extends BaseMapper<MaterialAuxiliaryAttrSkuEntity> {

    List<MaterialAuxiliaryAttrSkuEntity> selectSkuList(List<String> materialCodes, List<MaterialSkuSelectDTO> auxiliaryAttrs, Integer skuConditionSize);

    Page<MaterialAuxiliaryAttrSkuEntity> getList(String sql, Page<Object> page);
}
