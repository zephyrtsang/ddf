package com.yelink.dfs.open.v2.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v2.order.dto.WorkOrderBasicUnitInputRecordSelectDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderBasicUnitInputRecordVO;
import com.yelink.dfs.service.order.WorkOrderBasicUnitInputRecordService;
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
 * 生产工单生产基本单元接口
 * @author idea
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/work_orders/basic_unit")
@Tag(name = "任务中心/V2/工单投产记录接口")
public class WorkOrderBasicUnitOpenV2Controller extends BaseController {

    private WorkOrderBasicUnitInputRecordService workOrderBasicUnitInputRecordService;

    /**
     * 查询投产记录列表
     */
    @Operation(summary = "查询投产记录列表")
    @PostMapping("/input/record/list")
    public Result<PageResult<WorkOrderBasicUnitInputRecordVO>> list(@RequestBody WorkOrderBasicUnitInputRecordSelectDTO dto) {
        Page<WorkOrderBasicUnitInputRecordVO> page = workOrderBasicUnitInputRecordService.getList(dto);
        return Result.success(page);
    }

}
