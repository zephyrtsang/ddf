package com.yelink.dfs.mapper.task;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.task.TaskEntity;
import com.yelink.dfs.entity.task.dto.TaskPageDTO;
import com.yelink.dfs.entity.task.dto.TaskOverviewCountDTO;
import org.springframework.stereotype.Repository;

/**
 * @author zengzhengfu
 * @Date 2021-06-08 16:20
 */
@Repository
public interface TaskMapper extends BaseMapper<TaskEntity> {

    /**
     * 统计任务总览数据
     *
     * @param dto 查询条件
     * @return 任务统计数据
     */
    TaskOverviewCountDTO getTaskOverviewCount(TaskPageDTO dto);

}
