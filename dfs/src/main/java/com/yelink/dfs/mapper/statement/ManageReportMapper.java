package com.yelink.dfs.mapper.statement;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.statement.ManageReportEntity;
import com.yelink.dfs.entity.statement.dto.TaskResultSelectDTO;
import com.yelink.dfs.entity.statement.vo.TaskExecuteResultVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 报表管理(DfsManageReport)表数据库访问层
 *
 * @author makejava
 * @since 2023-07-04 10:39:42
 */
@Mapper
public interface ManageReportMapper extends BaseMapper<ManageReportEntity> {

    @Deprecated
    void updateManageReportById(@Param("manageReport") ManageReportEntity manageReport);

    /**
     * 报表定时任务：定时任务执行历史结果
     *
     * @param selectDTO
     * @param page
     * @return
     */
    Page<TaskExecuteResultVO> pageTaskExecuteResult(@Param("selectDTO") TaskResultSelectDTO selectDTO, Page<TaskExecuteResultVO> page);
}

