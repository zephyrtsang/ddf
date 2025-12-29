package com.yelink.dfs.service.task;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.task.TaskUserConfigEntity;

import java.util.List;


/**
 * @author idea
 */
public interface TaskUserConfigService extends IService<TaskUserConfigEntity> {

    /**
     * 查询当前用户下的任务id
     * @param
     * @return
     */
    List<Integer> curUserTask(String username, List<String> userTypes);
}

