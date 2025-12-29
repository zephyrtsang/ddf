package com.yelink.dfs.mapper.code;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.code.CodeResolverRuleEntity;

/**
 * CodeResolverRuleMapper
 *
 *
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
public interface CodeResolverRuleMapper extends BaseMapper<CodeResolverRuleEntity> {

    Page<CodeResolverRuleEntity> getList(String sql, Page<Object> page);
}
