package com.yelink.dfs.mapper.statement;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.statement.ManageSourceEntity;
import com.yelink.dfs.entity.statement.ManageSourceFieldEntity;
import com.yelink.dfs.entity.statement.ManageSourceParamEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 报表数据源(DfsManageSource)表数据库访问层
 *
 * @author makejava
 * @since 2024-06-26 10:32:10
 */
@Mapper
public interface ManageSourceMapper extends BaseMapper<ManageSourceEntity> {
    @Deprecated
    void insertManageSource(@Param("manageSource") ManageSourceEntity manageSource);

    @Deprecated
    void insertManageSourceField(@Param("sourceField") ManageSourceFieldEntity sourceField);

    @Deprecated
    void insertManageSourceParam(@Param("sourceParam") ManageSourceParamEntity sourceParam);

}

