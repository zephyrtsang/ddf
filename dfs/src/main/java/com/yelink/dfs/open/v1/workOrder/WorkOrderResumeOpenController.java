package com.yelink.dfs.open.v1.workOrder;


import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.order.dto.WorkOrderResumeSelectDTO;
import com.yelink.dfs.service.order.RecordWorkOrderResumeService;
import com.yelink.dfscommon.pojo.ResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 生产工单履历对外接口
 *
 * @author zengzf
 * @Date 2025/07/07 21:33
 */
@Slf4j
@RestController
@RequestMapping("/v1/open/work_order/resume")
@Tag(name = "任务中心/V1/生产工单接口")
public class WorkOrderResumeOpenController extends BaseController {

    @Resource
    private RecordWorkOrderResumeService recordWorkOrderResumeService;


    @PostMapping("/list")
    @Operation(summary = "查询工单履历接口")
    public ResponseData page(@RequestBody WorkOrderResumeSelectDTO dto) {
        return ResponseData.success(recordWorkOrderResumeService.getPage(dto));
    }

}
