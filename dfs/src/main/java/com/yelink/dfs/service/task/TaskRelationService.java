package com.yelink.dfs.service.task;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.task.TaskRelationEntity;
import com.yelink.dfs.entity.task.dto.TaskRelationDeleteDTO;
import com.yelink.dfs.entity.task.dto.TaskRelationUpsertDTO;


/**
 * @author idea
 */
public interface TaskRelationService extends IService<TaskRelationEntity> {

    void upsert(TaskRelationUpsertDTO dto);
    void delete(TaskRelationDeleteDTO dto);
}

