//package com.yelink.dfs.open.v2.order;
//
//import com.yelink.dfs.common.BaseController;
//import com.yelink.dfs.entity.order.RecordWorkOrderCountEntity;
//import com.yelink.dfs.entity.order.dto.RecordWorkOrderCountSelectDTO;
//import com.yelink.dfs.open.v2.order.vo.RecordWorkOrderCountVO;
//import com.yelink.dfs.service.order.RecordWorkOrderCountService;
//import com.yelink.dfscommon.pojo.Result;
//import com.yelink.dfscommon.utils.JacksonUtil;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import io.swagger.v3.oas.annotations.Operation;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import jakarta.annotation.Resource;
//
///**
// * 任务中心/工单计数记录V2
// *
// * @author shiqidi
// */
//@Tag(name = "任务中心/V2/工单计数记录")
//@Slf4j
//@RestController
//@RequestMapping("/v2/open/work_orders/record_count")
//public class RecordWorkOrderCountOpenV2Controller extends BaseController {
//
//    @Resource
//    private RecordWorkOrderCountService recordWorkOrderCountService;
//
//
//    @Operation(summary = "查询工单计数记录详情")
//    @PostMapping("/detail")
//    public Result<RecordWorkOrderCountVO> list(@RequestBody @Validated RecordWorkOrderCountSelectDTO dto) {
//        RecordWorkOrderCountEntity workOrderCount = recordWorkOrderCountService.getByWorkOrderNumber(dto.getWorkOrderNumber(), dto.getFid(), dto.getRecordDate());
//        return Result.success(JacksonUtil.convertObject(workOrderCount, RecordWorkOrderCountVO.class));
//    }
//
//
//}
