package com.yelink.dfs.open.v1.valuation;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.valuation.ValuationCalMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigStateEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigTypeEnum;
import com.yelink.dfs.entity.valuation.dto.ValuationConfigInsertDTO;
import com.yelink.dfs.entity.valuation.dto.ValuationConfigSelectDTO;
import com.yelink.dfs.entity.valuation.dto.ValuationConfigUpdateDTO;
import com.yelink.dfs.entity.valuation.vo.ValuationConfigVO;
import com.yelink.dfs.service.valuation.ValuationConfigService;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author idea
 */
@Tag(name = "配置中心/V1/工资配置接口")
@Slf4j
@RestController
@RequestMapping("/v1/open/valuation/config")
public class ValuationConfigOpenController {

    @Resource
    private ValuationConfigService valuationConfigService;

    @GetMapping("/method/list")
    @Operation(summary = "查询计价方式列表", description = "查询计价方式列表")
    public Result<List<CommonType>> methodList() {
        return Result.success(CommonType.covertToList(ValuationConfigMethodEnum.class));
    }

    @GetMapping("/cal_method/list")
    public Result<List<CommonType>> calMethodList() {
        return Result.success(CommonType.covertToList(ValuationCalMethodEnum.class));
    }


    @GetMapping("/type/list")
    @Operation(summary = "查询计价类型列表", description = "查询计价类型列表")
    public Result<List<CommonType>> typeList() {
        return Result.success(CommonType.covertToList(ValuationConfigTypeEnum.class));
    }

    @GetMapping("/state/list")
    @Operation(summary = "查询工资配置状态列表", description = "查询工资配置状态列表")
    public Result<List<CommonType>> stateList() {
        return Result.success(CommonType.covertToList(ValuationConfigStateEnum.class));
    }

    @PostMapping("/add")
    @Operation(summary = "新增工资配置", description = "新增工资配置")
    public Result<?> add(@RequestBody @Validated ValuationConfigInsertDTO dto){
        valuationConfigService.add(dto);
        return Result.success();
    }

    @PostMapping("/update")
    @Operation(summary = "更新工资配置", description = "新增工资配置")
    public Result<?> update(@RequestBody @Validated ValuationConfigUpdateDTO dto){
        valuationConfigService.update(dto);
        return Result.success();
    }

    @PostMapping("/checkExistNoAudit")
    @Operation(summary = "校验是否审核", description = "校验是否审核")
    public Result<Boolean> checkExistNoAudit(@RequestBody @Validated ValuationConfigUpdateDTO dto){
        return Result.success(valuationConfigService.checkExistNoAudit(dto));
    }

    @GetMapping("/delete")
    @Operation(summary = "删除工资配置", description = "删除工资配置")
    @Parameters({
            @Parameter(name = "id", description = "配置id", required = true)
    })
    public Result<?> delete(@RequestParam("id") Integer id){
        valuationConfigService.delete(id);
        return Result.success();
    }

    @GetMapping("/detail")
    @Operation(summary = "工资配置详情", description = "工资配置详情")
    @Parameters({
            @Parameter(name = "id", description = "配置id", required = true)
    })
    public Result<ValuationConfigVO> detail(@RequestParam("id") Integer id){
        ValuationConfigVO vo = valuationConfigService.detail(id);
        return Result.success(vo);
    }

    @Operation(summary = "工资配置分页查询")
    @PostMapping("/page")
    public Result<PageResult<ValuationConfigVO>> page(@RequestBody ValuationConfigSelectDTO dto){
        Page<ValuationConfigVO> page = valuationConfigService.getPage(dto);
        return Result.success(page);
    }

}
