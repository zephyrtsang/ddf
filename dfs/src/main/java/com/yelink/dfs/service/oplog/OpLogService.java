package com.yelink.dfs.service.oplog;

import com.asyncexcel.core.model.ExcelTask;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.oplog.OpLogExportDTO;
import com.yelink.dfs.entity.oplog.OpLogExportReq;
import com.yelink.dfs.entity.oplog.OpLogQueryDTO;
import com.yelink.dfs.entity.oplog.OpLogTimeRangeDTO;
import com.yelink.dfs.entity.oplog.OpLogEntity;

import java.util.List;

/**
 * 操作日志Service接口
 *
 * @author yelink
 * @version 2.0.0
 */
public interface OpLogService extends IService<OpLogEntity> {

    /**
     * 批量保存操作日志
     *
     * @param logs 日志列表
     * @return 保存成功的数量
     */
    int batchSave(List<OpLogEntity> logs);

    /**
     * 分页查询操作日志
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    Page<OpLogEntity> queryPage(OpLogQueryDTO queryDTO);

    /**
     * 转换为导出DTO
     *
     * @param entities 实体列表
     * @return 导出DTO列表
     */
    List<OpLogExportDTO> convertToExportDTO(List<OpLogEntity> entities);

    /**
     * 创建异步导出任务
     *
     * @param queryDTO 查询条件
     * @param username 当前用户名
     * @return 导出任务ID
     */
    Long exportTask(OpLogQueryDTO queryDTO, String username);

    /**
     * 分页查询导出任务列表
     *
     * @param current 当前页
     * @param size 每页大小
     * @return 任务列表
     */
    IPage<ExcelTask> queryExportTasks(Integer current, Integer size);

    /**
     * 查询导出任务详情
     *
     * @param taskId 任务ID
     * @return 任务详情
     */
    ExcelTask queryExportTask(Long taskId);

    /**
     * 获取时间范围枚举选项
     *
     * @return 时间范围选项列表
     */
    List<OpLogTimeRangeDTO> getTimeRangeOptions();

    /**
     * 创建异步导出任务V2（基于统一搜索框）
     *
     * @param exportReq 导出请求（基于QueryDTO）
     * @param username 当前用户名
     * @return 导出任务ID
     */
    Long exportTaskV2(OpLogExportReq exportReq, String username);
}

