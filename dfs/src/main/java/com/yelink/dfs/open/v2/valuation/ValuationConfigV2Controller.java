package com.yelink.dfs.open.v2.valuation;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.valuation.vo.ValuationConfigVO;
import com.yelink.dfs.open.v2.valuation.dto.*;
import com.yelink.dfs.service.valuation.ValuationConfigService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


/**
 * @author shiqidi
 */
@Tag(name = "配置中心/V2/工资配置接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/valuation/config")
public class ValuationConfigV2Controller {

    private ValuationConfigService valuationConfigService;

    @Operation(summary = "批量新增工资配置")
    @PostMapping("/batch/add")
    public Result<?> batchAddShift(@RequestBody @Valid ValuationInsertListDTO dto) {
        valuationConfigService.addBatch(dto.getAdds());
        return Result.success();
    }

    @Operation(summary = "批量更新工资配置")
    @PostMapping("/batch/update")
    public Result<?> batchUpdate(@RequestBody @Validated ValuationUpdateListDTO dto) {
        valuationConfigService.updateBatch(dto.getUpdates());
        return Result.success();
    }

    @Operation(summary = "批量删除工资配置")
    @DeleteMapping("/batch/delete")
    public Result<?> batchDelete(@RequestBody ValuationDeleteListDTO dto) {
        valuationConfigService.delete(dto.getIds());
        return Result.success();
    }

    @Operation(summary = "查询工资配置")
    @PostMapping("/detail")
    public Result<ValuationConfigVO> detail(@RequestBody @Validated ValuationDetailQueryDTO dto) {
        ValuationConfigVO detail = valuationConfigService.detail(dto.getId());
        return Result.success(detail);
    }

    @Operation(summary = "工资配置分页查询")
    @PostMapping("/list")
    public Result<PageResult<ValuationConfigVO>> page(@RequestBody ValuationConfigQueryDTO dto){
        Page<ValuationConfigVO> page = valuationConfigService.pageV2(dto);
        return Result.success(page);
    }
}
