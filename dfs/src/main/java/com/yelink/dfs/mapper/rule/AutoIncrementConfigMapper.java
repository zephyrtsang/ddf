package com.yelink.dfs.mapper.rule;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.rule.AutoIncrementConfigEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 自增序号配置Mapper
 */
@Mapper
public interface AutoIncrementConfigMapper extends BaseMapper<AutoIncrementConfigEntity> {
}