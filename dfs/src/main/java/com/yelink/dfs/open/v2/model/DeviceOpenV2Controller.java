package com.yelink.dfs.open.v2.model;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v2.model.dto.DeviceBatchInsertDTO;
import com.yelink.dfs.open.v2.model.dto.DeviceBatchUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.DeviceDeleteDTO;
import com.yelink.dfs.open.v2.model.dto.DeviceDetailQueryDTO;
import com.yelink.dfs.open.v2.model.dto.DeviceInsertOrUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.DeviceListDTO;
import com.yelink.dfs.open.v2.model.dto.DeviceQueryDTO;
import com.yelink.dfs.open.v2.model.vo.DeviceBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.DeviceBatchInsertResultVO;
import com.yelink.dfs.open.v2.model.vo.DeviceBatchUpdateResultVO;
import com.yelink.dfs.open.v2.model.vo.DeviceSyncResultVO;
import com.yelink.dfs.open.v2.model.vo.DeviceVO;
import com.yelink.dfs.service.device.DeviceService;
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

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2025/4/27
 */
@Tag(name = "工作中心/V2/设备接口")
@Slf4j
@RestController
@RequestMapping("/v2/open/device")
@AllArgsConstructor
@Validated
public class DeviceOpenV2Controller extends BaseController {

    private DeviceService deviceService;

    /**
     * 查询设备列表
     */
    @Operation(summary = "查询设备列表")
    @PostMapping("/list")
    public Result<PageResult<DeviceVO>> list(@RequestBody DeviceQueryDTO dto) {
        return Result.success(deviceService.getList2(dto));
    }

    /**
     * 设备详情
     */
    @Operation(summary = "设备详情", description = """
            支持通过设备编码或ID查询详情。
            查询优先级：优先使用设备编码，编码为空时使用ID。
            编码和ID至少需要提供一个。
            返回完整的设备信息，包括关联的厂区、车间、单位、类型等详细信息。
            返回状态码说明：
            DFS.DEVICE.0002: 设备不存在""")
    @PostMapping("/detail")
    public Result<DeviceVO> detail(@RequestBody DeviceDetailQueryDTO dto) {
        DeviceVO vo = deviceService.detailV2(dto);
        return Result.success(vo);
    }

    /**
     * 批量新增设备
     */
    @Operation(summary = "批量新增设备", description = """
            批量新增设备，已存在的设备编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.DEVICE.0001: 设备编码已存在
            DFS.DEVICE.0003: 设备编码不能为空
            DFS.DEVICE.0004: 设备名称不能为空
            DFS.DEVICE.0006: 设备数据校验错误""")
    @PostMapping("/batch/add")
    public Result<DeviceBatchInsertResultVO> batchAdd(@RequestBody @Valid DeviceBatchInsertDTO dto) {
        if (CollectionUtils.isEmpty(dto.getDevices())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            DeviceBatchInsertResultVO result = deviceService.batchInsertDevices(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            DeviceBatchInsertResultVO result = e.getOperationResult(DeviceBatchInsertResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量更新设备
     */
    @Operation(summary = "批量更新设备", description = """
            批量更新设备，只更新已存在的设备编码，不存在的设备编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.DEVICE.0002: 设备不存在
            DFS.DEVICE.0003: 设备编码不能为空
            DFS.DEVICE.0006: 设备数据校验错误""")
    @PostMapping("/batch/update")
    public Result<DeviceBatchUpdateResultVO> batchUpdate(@RequestBody @Valid DeviceBatchUpdateDTO dto) {
        if (CollectionUtils.isEmpty(dto.getDevices())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            DeviceBatchUpdateResultVO result = deviceService.batchUpdateDevices(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            DeviceBatchUpdateResultVO result = e.getOperationResult(DeviceBatchUpdateResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量删除设备
     */
    @Operation(summary = "批量删除设备", description = """
            删除设备会进行完整的业务校验。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.DEVICE.0002: 设备不存在
            DFS.DEVICE.0005: 设备状态不符合删除条件
            DFS.DEVICE.0006: 设备数据校验错误""")
    @DeleteMapping("/batch/delete")
    public Result<DeviceBatchDeleteResultVO> batchDelete(@RequestBody DeviceDeleteDTO dto) {
        try {
            DeviceBatchDeleteResultVO result = deviceService.batchDeleteDevices(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            DeviceBatchDeleteResultVO result = e.getOperationResult(DeviceBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 同步设备
     */
    @Operation(summary = "同步设备", description = """
            唯一标识:设备编码，不存在新增，存在则更新。
            返回详细的同步结果，包括新增、更新和失败的记录信息。
            返回状态码说明：
            DFS.DEVICE.0003: 设备编码不能为空
            DFS.DEVICE.0004: 设备名称不能为空
            DFS.DEVICE.0005: 设备使用状态不能为空
            DFS.DEVICE.0006: 设备使用状态值无效
            DFS.DEVICE.0007: 设备同步失败
            管理员账号不存在: 指定的管理员账号在系统中不存在""")
    @PostMapping("/upsert")
    public Result<DeviceSyncResultVO> sync(@RequestBody @Valid DeviceListDTO request) {
        DeviceSyncResultVO result = deviceService.syncDevices(request.getDevices());
        return Result.success(result);
    }

}


















































