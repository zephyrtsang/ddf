package com.yelink.dfs.service.impl.task;

import com.yelink.sdk.task.dto.TaskProgressDTO;
import com.yelink.sdk.task.dto.TaskProgressResp;
import com.yelink.sdk.task.service.TaskSdkInterface;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Slf4j
@Service
public class TaskSDKServiceImpl implements TaskSdkInterface {



    @Override
    public List<TaskProgressResp> getProgress(List<TaskProgressDTO> dto) {
        return null;
    }
}

