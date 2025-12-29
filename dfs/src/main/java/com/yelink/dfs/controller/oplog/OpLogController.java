package com.yelink.dfs.controller.oplog;

import com.asyncexcel.core.model.ExcelTask;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.oplog.OpLogEntity;
import com.yelink.dfs.entity.oplog.OpLogExportReq;
import com.yelink.dfs.entity.oplog.OpLogMongoEntity;
import com.yelink.dfs.entity.oplog.OpLogQueryDTO;
import com.yelink.dfs.entity.oplog.OpLogTimeRangeDTO;
import com.yelink.dfs.service.mongodb.MongodbService;
import com.yelink.dfs.filter.search.impl.OpLogSearchHandler;
import com.yelink.dfs.service.oplog.OpLogArchiveService;
import com.yelink.dfs.service.oplog.OpLogQueryRouter;
import com.yelink.dfs.service.oplog.OpLogService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志查询接口
 *
 * @author yelink
 * @version 2.0.0
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/oplog")
@Tag(name = "操作日志管理", description = "操作日志查询、导出等功能")
public class OpLogController extends BaseController {

    private final OpLogQueryRouter opLogQueryRouter;
    private final OpLogService opLogService;
    private final OpLogArchiveService opLogArchiveService;
    private final OpLogSearchHandler opLogSearchHandler;

    /**
     * 分页查询操作日志
     * <p>
     * 支持多种查询条件：
     * - 基础信息：用户名、模块、操作类型、对象ID等
     * - 时间范围：开始时间、结束时间
     * - 设备信息：设备类型、操作系统、浏览器
     * - 执行信息：状态、耗时范围
     * <p>
     * 智能路由：
     * - 自动判断查询热数据（MySQL）还是冷数据（MongoDB）
     * - 根据时间范围自动选择数据源
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    @Operation(summary = "分页查询操作日志", description = "支持多种查询条件，自动路由到热数据或冷数据")
    public ResponseData list(@RequestBody OpLogQueryDTO queryDTO) {
        Page<OpLogEntity> page = opLogQueryRouter.query(queryDTO);
        return success(page);
    }

    /**
     * 统一搜索框查询操作日志
     * <p>
     * 使用 Web Search Read 框架进行统一搜索查询：
     * - 支持灵活的过滤条件
     * - 支持排序和分页
     * - 返回标准化的 WebPageResult 结构
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @PostMapping("/list/search")
    @Operation(summary = "统一搜索框查询操作日志", description = "使用统一搜索框框架查询，支持灵活的过滤、排序和分页")
    public com.yelink.filter.domain.Result<WebPageResult<OpLogEntity>> listSearch(@RequestBody QueryDTO<?> queryDTO) {
        return com.yelink.filter.domain.Result.success(opLogSearchHandler.webSearchRead(queryDTO));
    }


    /**
     * 统一搜索框异步导出操作日志
     * <p>
     * 使用 Web Search Read 框架进行数据查询的异步导出：
     * - 支持灵活的过滤条件
     * - 支持排序
     * - 自动分批查询
     * - 后台异步处理
     *
     * @param exportReq 导出请求（基于QueryDTO）
     * @return 导出任务ID
     */
    @PostMapping("/export")
    @Operation(summary = "统一搜索框异步导出操作日志", description = "使用统一搜索框框架创建异步导出任务")
    public ResponseData exportV2(@RequestBody OpLogExportReq exportReq) {
        Long taskId = opLogService.exportTaskV2(exportReq, getUsername());
        return success(taskId);
    }

    /**
     * 分页查询导出任务列表
     *
     * @param current 当前页
     * @param size    每页大小
     * @return 任务列表
     */
    @GetMapping("/export/task/page")
    @Operation(summary = "查询导出任务列表", description = "分页查询当前用户的导出任务列表")
    public ResponseData exportTasks(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer size) {
        IPage<ExcelTask> page = opLogService.queryExportTasks(current, size);
        return success(page);
    }

    /**
     * 查询导出任务详情
     *
     * @param taskId 任务ID
     * @return 任务详情
     */
    @GetMapping("/export/task/{taskId}")
    @Operation(summary = "查询导出任务详情", description = "查询导出任务的进度和状态")
    public ResponseData exportTask(
            @Parameter(description = "任务ID") @PathVariable Long taskId) {
        ExcelTask task = opLogService.queryExportTask(taskId);
        return success(task);
    }

    /**
     * 获取时间范围枚举选项
     * <p>
     * 返回前端时间快捷选择组件可用的选项列表，后端已计算好具体时间范围：
     * - 今天：今天00:00:00 到 今天23:59:59
     * - 昨天：昨天00:00:00 到 昨天23:59:59
     * - 本周：本周一00:00:00 到 现在
     * - 上周：上周一00:00:00 到 上周日23:59:59
     * - 本月：本月1号00:00:00 到 现在
     * - 上月：上月1号00:00:00 到 上月最后一天23:59:59
     * - 近三月：3个月前的今天00:00:00 到 现在
     * - 近6月：6个月前的今天00:00:00 到 现在
     * - 半年以上：startTime和endTime为null，需要前端自己传递时间范围
     * <p>
     *
     * @return 时间范围选项列表（包含计算好的startTime和endTime）
     */
    @GetMapping("/time-range/options")
    @Operation(summary = "获取时间范围枚举选项", description = "返回包含计算好的时间范围的选项列表")
    public ResponseData getTimeRangeOptions() {
        List<OpLogTimeRangeDTO> options = opLogService.getTimeRangeOptions();
        return success(options);
    }

    /**
     * 手动归档操作日志
     * <p>
     * 归档超过6个月的操作日志到MongoDB
     *
     * @return 归档的日志数量
     */
    @PostMapping("/archive")
    @Operation(summary = "手动归档操作日志", description = "将超过6个月的操作日志从MySQL归档到MongoDB")
    public ResponseData archive() {
        log.info("手动触发操作日志归档任务，操作人：{}", getUsername());
        int count = opLogArchiveService.archiveOldLogs();
        log.info("手动归档任务完成，归档日志数量：{}", count);
        return success(count);
    }

    /**
     * 手动归档指定时间范围的操作日志
     * <p>
     * 归档指定时间范围的操作日志到MongoDB
     *
     * @param startTime 开始时间（格式：yyyy-MM-dd HH:mm:ss）
     * @param endTime   结束时间（格式：yyyy-MM-dd HH:mm:ss）
     * @return 归档的日志数量
     */
    @PostMapping("/archive/range")
    @Operation(summary = "归档指定时间范围的日志", description = "将指定时间范围的操作日志从MySQL归档到MongoDB")
    public ResponseData archiveByTimeRange(
            @Parameter(description = "开始时间（格式：yyyy-MM-dd HH:mm:ss）") @RequestParam String startTime,
            @Parameter(description = "结束时间（格式：yyyy-MM-dd HH:mm:ss）") @RequestParam String endTime) {
        log.info("手动触发指定时间范围归档任务，时间范围：{} 至 {}，操作人：{}", startTime, endTime, getUsername());
        int count = opLogArchiveService.archiveLogsByTimeRange(startTime, endTime);
        log.info("手动归档任务完成，归档日志数量：{}", count);
        return success(count);
    }

    /**
     * 获取归档统计信息
     * <p>
     * 返回热数据和冷数据的统计信息
     *
     * @return 归档统计信息
     */
    @GetMapping("/archive/statistics")
    @Operation(summary = "获取归档统计信息", description = "查询热数据和冷数据的统计信息")
    public ResponseData getArchiveStatistics() {
        OpLogArchiveService.ArchiveStatistics statistics = opLogArchiveService.getArchiveStatistics();
        return success(statistics);
    }

}

