package com.yelink.dfs.mapper.code;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.code.ScanCodeRuleEntity;

/**
 * CodeResolverRuleMapper
 *
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
public interface ScanCodeRuleMapper extends BaseMapper<ScanCodeRuleEntity> {

    Page<ScanCodeRuleEntity> getList(String sql, Page<Object> page);
}
