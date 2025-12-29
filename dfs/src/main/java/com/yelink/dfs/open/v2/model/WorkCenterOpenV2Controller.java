package com.yelink.dfs.open.v2.model;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v2.model.dto.WorkCenterBatchInsertDTO;
import com.yelink.dfs.open.v2.model.dto.WorkCenterBatchUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.WorkCenterDeleteDTO;
import com.yelink.dfs.open.v2.model.dto.WorkCenterDetailQueryDTO;
import com.yelink.dfs.open.v2.model.dto.WorkCenterListDTO;
import com.yelink.dfs.open.v2.model.dto.WorkCenterQueryDTO;
import com.yelink.dfs.open.v2.model.vo.WorkCenterBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.WorkCenterBatchInsertResultVO;
import com.yelink.dfs.open.v2.model.vo.WorkCenterBatchUpdateResultVO;
import com.yelink.dfs.open.v2.model.vo.WorkCenterDetailVO;
import com.yelink.dfs.open.v2.model.vo.WorkCenterSyncResultVO;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @description: 工作中心管理接口
 * @author: shuang
 * @time: 2020/12/9
 */
@Tag(name = "工作中心/V2/工作中心管理接口")
@Slf4j
@RestController
@RequestMapping("/v2/open/work/center")
@AllArgsConstructor
@Validated
public class WorkCenterOpenV2Controller extends BaseController {

    private WorkCenterService workCenterService;

    /**
     * 查询工作中心详情
     *
     * @return
     */
    @Operation(summary = "查询工作中心详情", description = "可通过id或者编码查询")
    @PostMapping("/detail")
    public Result<WorkCenterDetailVO> detail(@RequestBody WorkCenterDetailQueryDTO dto) {
        WorkCenterDetailVO vo = workCenterService.detailV2(dto);
        return Result.success(vo);
    }

    /**
     * 查询工作中心列表
     *
     * @return
     */
    @Operation(summary = "查询工作中心列表", description = "查询工作中心列表")
    @PostMapping("/list")
    public Result<PageResult<WorkCenterDetailVO>> list(@RequestBody WorkCenterQueryDTO dto) {
        return Result.success(workCenterService.getList2(dto));
    }

    /**
     * 批量新增工作中心
     *
     * @param dto 批量新增工作中心DTO
     * @return 新增结果
     */
    @Operation(summary = "批量新增工作中心", description = """
            批量新增工作中心，已存在的工作中心编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.WORK_CENTER.0001: 工作中心编码已存在
            DFS.WORK_CENTER.0004: 工作中心名称不能为空
            DFS.WORK_CENTER.0006: 工作中心数据校验错误""")
    @PostMapping("/batch/add")
    public Result<WorkCenterBatchInsertResultVO> batchAdd(@RequestBody @Valid WorkCenterBatchInsertDTO dto) {
        if (CollectionUtils.isEmpty(dto.getWorkCenters())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            WorkCenterBatchInsertResultVO result = workCenterService.batchInsertWorkCenters(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            WorkCenterBatchInsertResultVO result = e.getOperationResult(WorkCenterBatchInsertResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量更新工作中心
     *
     * @param dto 批量更新工作中心DTO
     * @return 更新结果
     */
    @Operation(summary = "批量更新工作中心", description = """
            批量更新工作中心，使用工作中心名称作为唯一标识，只更新已存在的工作中心，不存在的工作中心会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.WORK_CENTER.0002: 工作中心不存在
            DFS.WORK_CENTER.0006: 工作中心数据校验错误""")
    @PostMapping("/batch/update")
    public Result<WorkCenterBatchUpdateResultVO> batchUpdate(@RequestBody @Valid WorkCenterBatchUpdateDTO dto) {
        if (CollectionUtils.isEmpty(dto.getWorkCenters())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            WorkCenterBatchUpdateResultVO result = workCenterService.batchUpdateWorkCenters(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            WorkCenterBatchUpdateResultVO result = e.getOperationResult(WorkCenterBatchUpdateResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量删除工作中心
     *
     * @param dto 批量删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    @Operation(summary = "批量删除工作中心", description = """
            删除工作中心会进行完整的业务校验。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.WORK_CENTER.0002: 工作中心不存在
            DFS.WORK_CENTER.0006: 工作中心数据校验错误""")
    @DeleteMapping("/batch/delete")
    public Result<WorkCenterBatchDeleteResultVO> batchDelete(@RequestBody WorkCenterDeleteDTO dto) {
        try {
            WorkCenterBatchDeleteResultVO result = workCenterService.batchDeleteWorkCenters(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            WorkCenterBatchDeleteResultVO result = e.getOperationResult(WorkCenterBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 同步工作中心
     *
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    @Operation(summary = "同步工作中心", description = """
            唯一标识:工作中心编码，不存在新增，存在则更新。
            返回详细的同步结果，包括新增、更新和失败的记录信息。
            返回状态码说明：
            DFS.WORK_CENTER.0004: 工作中心名称不能为空
            DFS.WORK_CENTER.0007: 工作中心同步失败
            厂区名称不存在: 指定的厂区名称在系统中不存在
            DFS.USER.0001: 用户已被禁用或删除""")
    @PostMapping("/upsert")
    public Result<WorkCenterSyncResultVO> sync(@RequestBody @Valid WorkCenterListDTO request) {
        WorkCenterSyncResultVO result = workCenterService.syncWorkCenters(request.getWorkCenters());
        return Result.success(result);
    }

}
