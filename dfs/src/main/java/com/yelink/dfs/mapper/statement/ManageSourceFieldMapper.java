package com.yelink.dfs.mapper.statement;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.statement.ManageSourceFieldEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报表数据源字段表(DfsManageSourceField)表数据库访问层
 *
 * @author makejava
 * @since 2024-07-09 15:45:47
 */
@Mapper
public interface ManageSourceFieldMapper extends BaseMapper<ManageSourceFieldEntity> {

}

