package com.yelink.dfs.service.impl.task;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.task.TaskUserConfigMapper;
import com.yelink.dfs.service.task.TaskUserConfigService;
import com.yelink.dfs.entity.task.TaskUserConfigEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 * @author idea
 */
@Slf4j
@Service
public class TaskUserConfigServiceImpl extends ServiceImpl<TaskUserConfigMapper, TaskUserConfigEntity> implements TaskUserConfigService {

    @Override
    public List<Integer> curUserTask(String username, List<String> userTypes) {
        return this.lambdaQuery().eq(TaskUserConfigEntity::getUsername, username)
                .in(CollectionUtils.isNotEmpty(userTypes), TaskUserConfigEntity::getUserType, userTypes)
                .list().stream()
                .map(TaskUserConfigEntity::getTaskId)
                .collect(Collectors.toList());
    }
}

