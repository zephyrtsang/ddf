package com.yelink.dfs.mapper.common;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.open.v2.common.dto.DictVO;
import com.yelink.dfs.open.v2.material.dto.MaterialTypeQuerySqlDTO;
import com.yelink.dfs.open.v2.unit.dto.UnitQueryDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import org.springframework.stereotype.Repository;

/**
 * DictMapper
 *
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Repository
public interface DictMapper extends BaseMapper<DictEntity> {

    Page<DictEntity> getMaterialTypeList(MaterialTypeQuerySqlDTO sqlDTO, Page<Object> page);

    Page<DictVO> getList(String sql, Page<DictVO> page);

    Page<DictEntity> unitOpenList2(UnitQueryDTO dto, Page<Object> page);
}
