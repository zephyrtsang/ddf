package com.yelink.dfs.open.v2.valuation;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.valuation.dto.*;
import com.yelink.dfs.entity.valuation.vo.ValuationCalVO;
import com.yelink.dfs.open.v2.valuation.dto.ValuationCalInsertListDTO;
import com.yelink.dfs.open.v2.valuation.dto.ValuationCalQueryDTO;
import com.yelink.dfs.open.v2.valuation.dto.ValuationCalUpdateListDTO;
import com.yelink.dfs.service.valuation.ValuationCalService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.DateUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author shiqidi
 */
@Tag(name = "配置中心/V2/工资计算接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/valuation/cal")
public class ValuationCalV2Controller {

    private ValuationCalService valuationCalService;

    @PostMapping("/manual-cal")
    @Operation(summary = "重新计算")
    public Result<?> manualCal(@RequestBody @Validated ValuationCalManualDTO dto){
        List<Date> recordDates = new ArrayList<>();
        Date startTime = dto.getStartTime();
        Date endTime = dto.getEndTime();
        while (startTime.before(endTime) || startTime.equals(endTime)) {
            Date tmp = DateUtil.addDate(startTime, 1);
            recordDates.add(startTime);
            startTime = tmp;
        }
        valuationCalService.calTask(recordDates);
        return Result.success();
    }
    /**
     * 工资计算分页
     */
    @PostMapping("/list")
    @Operation(summary = "工资计算分页查询")
    public  Result<PageResult<ValuationCalVO>> page(@RequestBody ValuationCalQueryDTO dto){
        Page<ValuationCalVO> page = valuationCalService.pageV2(dto);
        return Result.success(page);
    }

    @Operation(summary = "审核工资")
    @PostMapping("/audit")
    public Result<?> audit(@RequestBody @Validated List<ValuationCalAuditDTO> dtoList){
        // 在主线程中获取请求上下文（用于异步方法中记录操作日志）
        com.yelink.oplog.context.RequestContextHelper.RequestContext context =
                com.yelink.oplog.context.RequestContextHelper.getCurrentContext();
        valuationCalService.audit(dtoList, context);
        return Result.success();
    }
    @Operation(summary = "批量新增上报")
    @PostMapping("/manual_report/add")
    public Result<?> manualReportAdd(@RequestBody @Validated ValuationCalInsertListDTO dto) {
        valuationCalService.manualReportBatchAdd(dto.getAdds());
        return Result.success();
    }

    @Operation(summary = "批量修改上报")
    @PostMapping("/update/")
    public Result<?> manualReportEdit(@RequestBody @Validated ValuationCalUpdateListDTO dto) {
        valuationCalService.manualReportBatchEdit(dto.getUpdates());
        return Result.success();
    }
}
