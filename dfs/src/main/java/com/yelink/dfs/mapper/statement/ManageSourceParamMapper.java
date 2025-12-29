package com.yelink.dfs.mapper.statement;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.statement.ManageSourceParamEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报表api数据源查询参数(DfsManageSourceParam)表数据库访问层
 *
 * @author makejava
 * @since 2024-07-09 15:45:48
 */
@Mapper
public interface ManageSourceParamMapper extends BaseMapper<ManageSourceParamEntity> {

}

