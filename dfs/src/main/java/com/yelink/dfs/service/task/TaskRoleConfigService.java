package com.yelink.dfs.service.task;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.task.TaskRoleConfigEntity;
import com.yelink.dfs.entity.task.dto.TaskRoleConfigSelectDTO;
import com.yelink.dfs.entity.task.dto.TaskRoleConfigUpdateDTO;
import com.yelink.dfs.entity.task.vo.TaskRoleConfigVO;

import java.util.List;


/**
 * @author idea
 */
public interface TaskRoleConfigService extends IService<TaskRoleConfigEntity> {

    /**
     * 配置角色配置
     * @param dto 入参
     * @return 配置列表
     */
    List<TaskRoleConfigVO> listConfig(TaskRoleConfigSelectDTO dto);

    /**
     * 更新角色配置
     * @param dto 入参
     */
    void updateConfig(TaskRoleConfigUpdateDTO dto);

    /**
     * 获取当前用户 的 单据类型
     * @return 单据类型列表
     */
    List<String> curUserRoleOrderCategory(String username);
}

