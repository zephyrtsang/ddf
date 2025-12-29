package com.yelink.dfs.mapper.statement;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.statement.ManageReportTypeRelationEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报表和类型关联表(DfsManageReportTypeRelation)表数据库访问层
 *
 * @author makejava
 * @since 2024-08-16 11:26:59
 */
@Mapper
public interface ManageReportTypeRelationMapper extends BaseMapper<ManageReportTypeRelationEntity> {

}

