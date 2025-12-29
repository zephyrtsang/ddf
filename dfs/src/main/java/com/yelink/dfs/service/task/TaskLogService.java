package com.yelink.dfs.service.task;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.task.TaskLogEntity;
import com.yelink.dfs.entity.task.vo.TaskLogVO;

import java.util.List;


/**
 * @author idea
 */
public interface TaskLogService extends IService<TaskLogEntity> {


    /**
     * 通过任务id查任务日志列表
     * @param taskId 任务id
     * @return 日志列表
     */
    List<TaskLogVO> listByTaskId(Integer taskId);
}

