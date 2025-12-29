package com.yelink.dfs.open.v2.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.alarm.dto.ExceptionManagerDetailVO;
import com.yelink.dfs.open.v2.alarm.dto.AlarmQueryDTO;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @Description: 工单异常记录接口V2
 * @Author: zhuangwq
 * @Date: 2022/9/16
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/work/order/exception")
@Tag(name = "任务中心/V2/工单异常记录接口")
public class WorkOrderExceptionOpenV2Controller extends BaseController {

    private AlarmService alarmService;

    /**
     * 查询工单异常记录列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询工单异常记录列表", description = "查询工单异常记录列表")
    @PostMapping("/list")
    public Result<PageResult<ExceptionManagerDetailVO>> exceptionList(@RequestBody AlarmQueryDTO dto) {
        Page<ExceptionManagerDetailVO> page = alarmService.exceptionList(dto);
        return Result.success(page);
    }
    //
    ///**
    // * 批量添加工单异常记录
    // *
    // * @param list
    // */
    //@Operation(summary = "批量添加工单异常记录")
    //@PostMapping("/batch/add")
    //public Result<List<Integer>> batchAddExceptions(@RequestBody List<AlarmInsertDTO> list) {
    //    List<Integer> ids = alarmService.batchAddExceptions(list);
    //    return Result.success(ids);
    //}

    ///**
    // * 批量更新工单异常记录
    // *
    // * @param list
    // */
    //@Operation(summary = "批量更新工单异常记录")
    //@PostMapping("/batch/update")
    //public Result batchUpdateExceptions(@RequestBody List<AlarmUpdateDTO> list) {
    //    alarmService.batchUpdateExceptions(list);
    //    return Result.success();
    //}

}
