package com.yelink.dfs.mapper.barcode;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfscommon.entity.dfs.barcode.LabelEntity;

/**
 * LabelMapper
 *
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
public interface LabelMapper extends BaseMapper<LabelEntity> {

    /**
     * 查询标签模板列表
     * @param sql
     * @param page
     * @return
     */
    Page<LabelEntity> getList(String sql, Page<Object> page);
}
