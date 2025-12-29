package com.yelink.dfs.mapper.shift;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.shift.ShiftEntity;

/**
 *
 * @author idea
 */
public interface ShiftMapper extends BaseMapper<ShiftEntity> {

    Page<ShiftEntity> pageV2(String sql, Page<Object> page);
}
