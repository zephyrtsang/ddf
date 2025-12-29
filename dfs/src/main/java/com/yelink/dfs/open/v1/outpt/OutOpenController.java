package com.yelink.dfs.open.v1.outpt;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.outpt.dto.OutputDTO;
import com.yelink.dfs.open.v1.outpt.dto.OutputReqDTO;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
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
 * @Description: 产量对外接口
 * @Author: zengzhengfu
 * @Date: 2022/6/15
 */
@Tag(name = "指标中心/V1/产量接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/outputs")
public class OutOpenController extends BaseController {

    private RecordWorkOrderDayCountService recordWorkOrderDayCountService;

    /**
     * 每日产量
     *
     * @return
     */
    @Operation(summary = "每日产量", description = "每日产量", hidden = true)
    @PostMapping()
    public Result<List<OutputDTO>> list(@RequestBody OutputReqDTO dto) {
        return Result.success(recordWorkOrderDayCountService.outputOpenList(dto));
    }

}
