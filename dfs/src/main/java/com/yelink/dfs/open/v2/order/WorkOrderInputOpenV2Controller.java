package com.yelink.dfs.open.v2.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.order.WorkOrderInputEntity;
import com.yelink.dfs.open.v2.order.dto.InputQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderInputAddDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderInputUpdateDTO;
import com.yelink.dfs.service.order.WorkOrderInputService;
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

import java.util.List;


/**
 * @Description: 工单投入记录接口V2
 * @Author: zhuangwq
 * @Date: 2022/9/16
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/work/order/input")
@Tag(name = "任务中心/V2/工单投入记录接口")
public class WorkOrderInputOpenV2Controller extends BaseController {

    private WorkOrderInputService workOrderInputService;

    /**
     * 查询投入记录列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询投入记录列表", description = "查询投入记录列表")
    @PostMapping("/list")
    public Result<PageResult<WorkOrderInputEntity>> list(@RequestBody InputQueryDTO dto) {
        Page<WorkOrderInputEntity> page = workOrderInputService.getList(dto);
        return Result.success(page);
    }

    /**
     * 批量添加投入记录
     *
     * @param list
     * @return
     */
    @Operation(summary = "批量添加投入记录", description = "批量添加投入记录")
    @PostMapping("/batch/add")
    public Result<List<Integer>> batchAdd(@RequestBody List<WorkOrderInputAddDTO> list) {
        List<Integer> ids = workOrderInputService.batchAdd(list, getUsername());
        return Result.success(ids);
    }

    /**
     * 批量更新投入记录
     *
     * @param list
     * @return
     */
    @Operation(summary = "批量更新投入记录", description = "批量更新投入记录")
    @PostMapping("/batch/update")
    public Result batchUpdate(@RequestBody List<WorkOrderInputUpdateDTO> list) {
        workOrderInputService.batchUpdate(list, getUsername());
        return Result.success();
    }
}
