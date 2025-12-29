package com.yelink.dfs.open.v2.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.order.WorkOrderRemarkEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderRemarkInsertDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderRemarkUpdateDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderRemarkQueryDTO;
import com.yelink.dfs.service.order.WorkOrderRemarkService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 任务中心/工单生产备注接口V2
 *
 * @author shiqidi
 */
@Tag(name = "任务中心/V2/工单生产备注接口")
@Slf4j
@RestController
@RequestMapping("/v2/open/work_orders/remark")
public class WorkOrderRemarkOpenV2Controller extends BaseController {

    @Resource
    private WorkOrderRemarkService workOrderRemarkService;

    /**
     * 查询工单生产备注列表
     * @param dto
     * @return
     */
    @Operation(summary = "查询工单生产备注列表", description = "查询工单生产备注列表")
    @PostMapping("/list")
    public Result<PageResult<WorkOrderRemarkEntity>> list(@RequestBody WorkOrderRemarkQueryDTO dto) {
        Page<WorkOrderRemarkEntity> page = workOrderRemarkService.getList(dto);
        return Result.success(page);
    }

    /**
     * 批量添加工单生产备注
     * @param list
     * @return
     */
    @Operation(summary = "批量添加工单生产备注", description = "批量添加工单生产备注")
    @PostMapping("/batch/add")
    public Result<List<Integer>> batchAdd(@RequestBody @Validated List<WorkOrderRemarkInsertDTO> list) {
        List<Integer> ids = workOrderRemarkService.batchAdd(list);
        return Result.success(ids);
    }

    /**
     * 批量修改工单生产备注
     * @param list
     * @return
     */
    @Operation(summary = "批量修改工单生产备注", description = "批量修改工单生产备注")
    @PostMapping("/batch/update")
    public Result batchUpdate(@RequestBody @Validated List<WorkOrderRemarkUpdateDTO> list) {
        workOrderRemarkService.batchUpdate(list);
        return Result.success();
    }

}
