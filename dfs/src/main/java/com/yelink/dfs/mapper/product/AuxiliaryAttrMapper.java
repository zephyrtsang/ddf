package com.yelink.dfs.mapper.product;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrEntity;
import org.springframework.stereotype.Repository;

/**
 * CraftMapper
 *
 * @author zengzhengfu
 * @Date 2021-03-08 09:30
 */
@Repository
public interface AuxiliaryAttrMapper extends BaseMapper<AuxiliaryAttrEntity> {

    Page<AuxiliaryAttrEntity> getList(String sql, Page<Object> page);
}
