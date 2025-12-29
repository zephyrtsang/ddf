package com.yelink.dfs.service.impl.task.handler;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.task.dto.TaskConfigGroupDTO;
import com.yelink.sdk.task.constant.TaskGroupTypeEnum;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 用户组处理器
 * @author idea
 */
public interface TaskGroupHandler {
    /**
     * 任务组枚举
     * @return 枚举
     */
    TaskGroupTypeEnum groupEnum();

    /**
     * 校验任务组
     * @param originGroups 任务组
     * @return 格式化的任务组: Map<组名, username集合>
     */
    default Map<String, List<String>> formatGroup(List<TaskConfigGroupDTO> originGroups) {
        if(CollUtil.isEmpty(originGroups)) {
            throw new RuntimeException("任务组不能为空");
        }
        // 并归重复组，重复人的数据
        Map<String, List<String>> groups = originGroups.stream().filter(Objects::nonNull).collect(Collectors.groupingBy(
                TaskConfigGroupDTO::getTaskGroup,
                Collectors.mapping(TaskConfigGroupDTO::getTaskSuperintendents, Collectors.toList())
        )).entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().flatMap(List::stream).filter(Objects::nonNull).distinct().collect(Collectors.toList())
        ));
        if(CollUtil.isEmpty(groups)) {
            throw new RuntimeException("任务组内容有误");
        }
        verifyGroup(groups);
        return groups;
    }
    /**
     * 校验任务组
     * @param groups 任务组
     */
    void verifyGroup(Map<String, List<String>> groups);

    /**
     * 用户可见范围
     * @param username 用户名
     * @return 组名集合
     */
    List<String> visibleRang(String username);
}
