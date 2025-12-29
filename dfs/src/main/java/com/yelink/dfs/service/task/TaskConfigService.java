package com.yelink.dfs.service.task;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.dfs.FormFieldRuleConfigEntity;
import com.yelink.dfs.entity.task.TaskConfigEntity;
import com.yelink.dfs.entity.task.dto.TaskConfigSelectDTO;
import com.yelink.dfs.entity.task.dto.TaskConfigUpdateDTO;
import com.yelink.dfs.entity.task.vo.TaskConfigVO;
import com.yelink.sdk.task.constant.TaskGroupTypeEnum;

import java.util.List;
import java.util.Map;


/**
 * @author idea
 */
public interface TaskConfigService extends IService<TaskConfigEntity> {


    /**
     * 更新任务配置
     * @param dto 入参
     */
    void updateConfig(TaskConfigUpdateDTO dto);

    /**
     * 分页查
     * @param dto 入参
     * @return 分页
     */
    Page<TaskConfigVO> pageConfig(TaskConfigSelectDTO dto);

    /**
     * 任务配置明细
     * @param orderCategory 单据类型
     * @return 明细
     */
    TaskConfigVO detail(String orderCategory);

    /**
     * 获取用户可视范围
     * @param inputUsername 用户名 选填, 默认当前用户
     * @return Map<任务组类型, 组名集合>
     */
    Map<TaskGroupTypeEnum, List<String>> userVisibleRang(String inputUsername);

    /**
     * 获取单据类型所包含的字段
     * @param orderCategory 单据类型
     * @return 表单配置的字段
     */
    List<FormFieldRuleConfigEntity> orderCategoryColumn(String orderCategory);
}

