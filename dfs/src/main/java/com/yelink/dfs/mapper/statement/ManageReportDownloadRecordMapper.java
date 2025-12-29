package com.yelink.dfs.mapper.statement;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.statement.ManageReportDownloadRecordEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报表管理定时任务关联表(DfsManageReportTaskRelate)表数据库访问层
 *
 * @author makejava
 * @since 2023-07-31 10:42:22
 */
@Mapper
public interface ManageReportDownloadRecordMapper extends BaseMapper<ManageReportDownloadRecordEntity> {

}

