package com.yelink.dfs.open.v1.task;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.task.dto.TaskDeleteDTO;
import com.yelink.dfs.entity.task.dto.TaskRelationDeleteDTO;
import com.yelink.dfs.entity.task.dto.TaskRelationTreeQueryDTO;
import com.yelink.dfs.entity.task.dto.TaskRelationUpsertDTO;
import com.yelink.dfs.entity.task.dto.TaskRouteRegisterDTO;
import com.yelink.dfs.entity.task.dto.TaskUpsertDTO;
import com.yelink.dfs.entity.task.vo.TaskRelationTreeVO;
import com.yelink.dfs.service.task.TaskRelationService;
import com.yelink.dfs.service.task.TaskRouteConfigService;
import com.yelink.dfs.service.task.TaskService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * @author idea
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/task")
@Tag(name = "任务中心/V1/任务操作")
public class TaskOpenController extends BaseController {

    private TaskService taskService;
    private TaskRelationService taskRelationService;
    private TaskRouteConfigService taskRouteConfigService;

    /**
     * 新增/更新任务
     */
    @Operation(summary = "新增/更新任务", description = "支持设置任务的上游关系、任务人员配置、任务行数据等。如果任务已存在则更新，不存在则新增并自动设置根信息。")
    @PostMapping("/upsert")
    public Result<?> upsertTask(@RequestBody @Validated TaskUpsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        taskService.upsert(dto);
        return Result.success();
    }

    /**
     * 删除任务
     */
    @Operation(summary = "删除任务", description = "删除任务时会同时清理相关的任务人员配置、任务行数据、任务路由等关联信息。删除操作不可逆，请谨慎使用。")
    @PostMapping("/delete")
    public Result<?> deleteTask(@RequestBody @Validated TaskDeleteDTO dto) {
        taskService.delete(dto);
        return Result.success();
    }

    /**
     * 新增/更新任务关联项
     */
    @Operation(summary = "新增/更新任务关联项",
            description = "建立或更新任务之间的关联关系。用于设置任务的上下游依赖关系，支持一对多的关联配置。关联关系用于构建完整的任务链路和依赖图谱。")
    @PostMapping("/upsert_relation")
    public Result<?> upsertTaskRelation(@RequestBody @Validated TaskRelationUpsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        taskRelationService.upsert(dto);
        return Result.success();
    }

    /**
     * 删除任务关联项
     */
    @Operation(summary = "删除任务关联项",
            description = "删除指定的任务关联关系。用于解除任务之间的上下游依赖关系。删除关联关系后，相关任务将不再显示在对方的上下游链路中。")
    @PostMapping("/delete_relation")
    public Result<?> deleteTaskRelation(@RequestBody @Validated TaskRelationDeleteDTO dto) {
        taskRelationService.delete(dto);
        return Result.success();
    }

    /**
     * 查询任务关系树
     * 根据单据类型、单据编号、物料行id查询完整的上下游关系树
     */
    @Operation(summary = "查询任务关系树",
            description = "支持单个或多个物料行查询，返回每个任务的独立关系树列表。每个关系树包含当前任务及其完整的上游链路和下游链路，避免循环引用。")
    @PostMapping("/relation_tree")
    public Result<List<TaskRelationTreeVO>> queryTaskRelationTree(@RequestBody @Validated TaskRelationTreeQueryDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        List<TaskRelationTreeVO> result = taskService.getTaskRelationTree(dto);
        return Result.success(result);
    }

    /**
     * 批量注册任务路由配置
     */
    @Operation(summary = "批量注册任务路由配置", description = "支持批量新增和覆盖更新任务路由配置，系统会自动校验接口URL格式。操作失败时会回滚整个批次。")
    @PostMapping("/route/upsert")
    public Result<?> batchRegisterTaskRoute(@RequestBody @Validated List<TaskRouteRegisterDTO> dtoList, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        if (dtoList == null || dtoList.isEmpty()) {
            return Result.success();
        }
        log.info("批量注册任务路由配置: 数量={}", dtoList.size());
        try {
            taskRouteConfigService.batchRegisterTaskRoute(dtoList);
            log.info("成功批量注册任务路由配置: 数量={}", dtoList.size());
            return Result.success();
        } catch (Exception e) {
            log.error("批量注册任务路由配置失败: 数量={}, error={}", dtoList.size(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 批量删除任务路由配置
     */
    @Operation(summary = "批量删除任务路由配置", description = "根据单据类型列表删除对应的所有路由配置。用于批量清理不再需要的路由配置。")
    @PostMapping("/route/batch/delete")
    public Result<?> batchDeleteTaskRoute(@RequestBody List<String> orderCategories) {
        if (CollectionUtils.isEmpty(orderCategories)) {
            return Result.success();
        }
        try {
            taskRouteConfigService.batchDeleteByOrderCategories(orderCategories);
            return Result.success();
        } catch (Exception e) {
            log.error("批量删除任务路由配置失败: orderCategories={}, error={}", orderCategories, e.getMessage(), e);
            throw e;
        }
    }
}
