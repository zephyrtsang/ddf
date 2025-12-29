package com.yelink.dfs.open.v2.shift;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.shift.ShiftEntity;
import com.yelink.dfs.open.v1.shift.dto.ShiftVO;
import com.yelink.dfs.open.v2.shift.dto.ShiftBatchDeleteDTO;
import com.yelink.dfs.open.v2.shift.dto.ShiftInsertListDTO;
import com.yelink.dfs.open.v2.shift.dto.ShiftQueryDTO;
import com.yelink.dfs.open.v2.shift.dto.ShiftQueryDetailDTO;
import com.yelink.dfs.open.v2.shift.dto.ShiftSyncListDTO;
import com.yelink.dfs.open.v2.shift.dto.ShiftUpdateListDTO;
import com.yelink.dfs.open.v2.shift.vo.ShiftBatchDeleteResultVO;
import com.yelink.dfs.open.v2.shift.vo.ShiftBatchInsertResultVO;
import com.yelink.dfs.open.v2.shift.vo.ShiftBatchUpdateResultVO;
import com.yelink.dfs.open.v2.shift.vo.ShiftSyncResultVO;
import com.yelink.dfs.service.shift.ShiftService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author shiqidi
 */
@Tag(name = "配置中心/V2/班次配置接口")
@Slf4j
@RestController
@AllArgsConstructor
@Validated
@RequestMapping("/v2/open/shifts")
public class ShiftOpenV2Controller extends BaseController {

    private ShiftService shiftService;


    @Operation(summary = "批量新增班次配置", description = """
            批量新增班次，已存在的班次编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.SHIFT.0001: 班次类型已存在
            DFS.SHIFT.0003: 班次类型不能为空
            DFS.SHIFT.0004: 上班时间不能为空
            """)
    @PostMapping("/batch/add")
    public Result<ShiftBatchInsertResultVO> batchAddShift(@RequestBody @Valid ShiftInsertListDTO request) {
        try {
            ShiftBatchInsertResultVO result = shiftService.batchInsertShiftsV2(request.getShifts());
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            ShiftBatchInsertResultVO result = e.getOperationResult(ShiftBatchInsertResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }


    @Operation(summary = "批量更新班次配置", description = """
            批量更新班次，只更新已存在的班次编码，不存在的班次编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.SHIFT.0001: 班次类型已存在
            DFS.SHIFT.0002: 班次不存在
            DFS.SHIFT.0003: 班次类型不能为空
            """)
    @PostMapping("/batch/update")
    public Result<ShiftBatchUpdateResultVO> batchUpdateShift(@RequestBody @Valid ShiftUpdateListDTO request) {
        try {
            ShiftBatchUpdateResultVO result = shiftService.batchUpdateShiftsV2(request.getShifts());
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            ShiftBatchUpdateResultVO result = e.getOperationResult(ShiftBatchUpdateResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    @Operation(summary = "批量删除班次配置", description = """
            删除班次会进行完整的业务校验。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.SHIFT.0002: 班次不存在
            返回详细的成功和失败信息""")
    @DeleteMapping("/batch/delete")
    public Result<ShiftBatchDeleteResultVO> deleteShift(@RequestBody @Valid ShiftBatchDeleteDTO dto) {
        try {
            ShiftBatchDeleteResultVO result = shiftService.batchDeleteShiftsV2(dto.getShiftTypes());
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            ShiftBatchDeleteResultVO result = e.getOperationResult(ShiftBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    @Operation(summary = "同步班次配置", description = """
            唯一标识:班次编码，不存在新增，存在则更新。
            返回详细的同步结果，包括新增、更新和失败的记录信息。
            返回状态码说明：
            DFS.SHIFT.0001: 班次类型已存在
            DFS.SHIFT.0002: 班次不存在
            DFS.SHIFT.0003: 班次类型不能为空
            DFS.SHIFT.0004: 上班时间不能为空
            同步的数据中班次类型重复: 同一批次数据中存在重复的班次类型
            """)
    @PostMapping("/upsert")
    public Result<ShiftSyncResultVO> syncShifts(@RequestBody @Valid ShiftSyncListDTO request) {
        ShiftSyncResultVO result = shiftService.syncShifts(request.getShifts());
        return Result.success(result);
    }

    @Operation(summary = "获取班次配置详情", description = "根据班次类型查询班次配置详情，班次类型不能为空或空字符串")
    @PostMapping("/detail")
    public Result<ShiftVO> getShiftDetail(@RequestBody @Validated ShiftQueryDetailDTO dto) {
        ShiftEntity entity = shiftService.lambdaQuery()
                .eq(ShiftEntity::getShiftType, dto.getShiftType())
                .one();
        if (entity == null) {
            throw new ResponseException(RespCodeEnum.DFS_SHIFT_NOT_FOUND);
        }
        ShiftVO vo = JacksonUtil.convertObject(entity, ShiftVO.class);
        return Result.success(vo);
    }

    @Operation(summary = "查询班次配置列表", description = "班次配置")
    @PostMapping("/list")
    public Result<PageResult<ShiftVO>> pageV2(@RequestBody ShiftQueryDTO dto) {
        Page<ShiftEntity> page = shiftService.pageV2(dto);
        return Result.success(JacksonUtil.convertPage(page, ShiftVO.class));
    }



}







