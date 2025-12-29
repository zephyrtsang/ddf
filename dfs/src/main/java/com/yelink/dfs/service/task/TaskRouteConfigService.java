package com.yelink.dfs.service.task;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.task.TaskEntity;
import com.yelink.dfs.entity.task.TaskRouteConfigEntity;
import com.yelink.dfs.entity.task.dto.TaskRouteQueryDTO;
import com.yelink.dfs.entity.task.dto.TaskRouteRegisterDTO;
import com.yelink.dfs.entity.task.vo.TaskRouteResultVO;

import java.util.List;

/**
 * 任务路由配置服务接口
 * @author dfs-system
 * @date 2025-01-08
 */
public interface TaskRouteConfigService extends IService<TaskRouteConfigEntity> {

    /**
     * 获取默认任务路由
     * 优先返回标记为默认的路由配置，如果没有默认配置，则按优先级返回第一条
     * @param dto 查询条件
     * @return 默认路由结果
     */
    TaskRouteResultVO getDefaultTaskRoute(TaskRouteQueryDTO dto);

    /**
     * 根据任务实体获取默认路由
     * @param taskEntity 任务实体
     * @return 默认路由结果
     */
    TaskRouteResultVO getDefaultTaskRouteByEntity(TaskEntity taskEntity);

    /**
     * 批量注册任务路由配置
     * @param dtoList 注册信息列表
     */
    void batchRegisterTaskRoute(List<TaskRouteRegisterDTO> dtoList);

    /**
     * 根据单据类型列表批量删除路由配置
     * @param orderCategories 单据类型列表
     */
    void batchDeleteByOrderCategories(List<String> orderCategories);

}
