package com.yelink.dfs.service.impl.task;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.task.TaskLogMapper;
import com.yelink.dfs.service.task.TaskLogService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.entity.task.TaskLogEntity;
import com.yelink.dfs.entity.task.vo.TaskLogVO;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 *
 * @author idea
 */
@Slf4j
@Service
public class TaskLogServiceImpl extends ServiceImpl<TaskLogMapper, TaskLogEntity> implements TaskLogService {

    @Resource
    private SysUserService userService;
    @Override
    public List<TaskLogVO> listByTaskId(Integer taskId) {
        List<TaskLogEntity> taskLogs = lambdaQuery().eq(TaskLogEntity::getTaskId, taskId).list();
        List<TaskLogVO> logs = JacksonUtil.convertArray(taskLogs, TaskLogVO.class);
        List<String> operators = logs.stream().map(TaskLogVO::getOperator).collect(Collectors.toList());
        Map<String, String> userNameNickMap = userService.getUserNameNickMap(operators);
        for (TaskLogVO logVO : logs) {
            logVO.setOperatorName(userNameNickMap.get(logVO.getOperator()));
        }
        return logs;
    }
}

