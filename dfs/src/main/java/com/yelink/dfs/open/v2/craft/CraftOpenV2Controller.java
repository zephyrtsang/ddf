package com.yelink.dfs.open.v2.craft;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.product.ProcedureDefectSchemeEntity;
import com.yelink.dfs.filter.search.impl.CraftSearchHandler;
import com.yelink.dfs.open.v2.common.dto.AppendixDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftAppendixDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftBatchDeleteDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftDetailQueryDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureControllerConfigBatchUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureDefectSchemeBatchUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureDeviceTypeBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureMaintainSchemeBatchUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureMaterialBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureMaterialUsedBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedurePostBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureProcessAssemblyBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureProcessParameterConfigBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureQueryDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureWorkHourBatchUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftQueryDTO;
import com.yelink.dfs.open.v2.craft.dto.NewestCraftDTO;
import com.yelink.dfs.open.v2.craft.vo.*;
import com.yelink.dfs.open.v2.order.vo.WorkOrderDetailVO;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.ProcedureDefectSchemeService;
import com.yelink.dfs.service.product.ProcedureFileService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.filter.domain.WebPageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zhuang
 * @description 物料对外接口
 * @Date 2022/9/19
 */
@Tag(name = "工艺中心/V2/工艺接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/crafts")
public class CraftOpenV2Controller extends BaseController {

    private final ProcedureFileService procedureFileService;
    private final CraftProcedureService craftProcedureService;
    private final CraftService craftService;
    private final ProcedureDefectSchemeService procedureDefectSchemeService;
    private final CraftSearchHandler craftSearchHandler;


    /**
     * 查询工艺工序附件列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询工艺工序附件列表")
    @PostMapping("/appendix/list")
    public Result<List<AppendixDTO>> appendixList(@RequestBody @Validated CraftAppendixDTO dto) {
        List<AppendixDTO> list = procedureFileService.getList(dto);
        return Result.success(list);
    }
    @Operation(summary = "查询工艺工序列表")
    @PostMapping("/craft_procedure/list")
    public Result<PageResult<CraftProcedureVO>> craftProcedureList(@RequestBody CraftProcedureQueryDTO dto) {
        Page<CraftProcedureVO> page = craftProcedureService.craftProcedureList(dto);
        return Result.success(page);
    }

    @Operation(summary = "查询工艺列表", hidden = true)
    @PostMapping("/craft/list")
    public Result<PageResult<CraftSimpleVO>> page(@RequestBody CraftQueryDTO dto) {
        Page<CraftSimpleVO> r = craftService.pageV2(dto);
        return Result.success(r);
    }

    @Operation(summary = "查询工艺列表")
    @PostMapping("/craft/list/search")
    public com.yelink.filter.domain.Result<WebPageResult<CraftDetailVO>> searchList(@RequestBody CraftQueryDTO dto) {
        return com.yelink.filter.domain.Result.success(craftSearchHandler.webSearchRead(dto));
    }

    @Operation(summary = "查询工艺详情")
    @PostMapping("/craft/detail")
    public Result<CraftCompleteVO> detail(@RequestBody @Validated CraftDetailQueryDTO dto) {
        return Result.success(craftService.detailV2(dto));
    }

    @Operation(summary = "获取最新的工艺")
    @PostMapping("/newest")
    public Result<CraftCompleteVO> newest(@RequestBody @Validated NewestCraftDTO dto) {
        return Result.success(craftService.newest(dto));
    }

    @Operation(summary = "批量新增工艺")
    @PostMapping("/craft/batch/add")
    public Result<?> batchAdd(@RequestBody @Validated CraftBatchUpsertDTO dto) {
        craftService.batchAdd(dto);
        return Result.success();
    }

    @Operation(summary = "批量更新工艺")
    @PostMapping("/craft/batch/update")
    public Result<?> batchUpdate(@RequestBody @Validated CraftBatchUpsertDTO dto) {
        craftService.batchUpdate(dto);
        return Result.success();
    }

    @Operation(summary = "批量同步工艺")
    @PostMapping("/craft/batch/upsert")
    public Result<?> batchUpsert(@RequestBody @Validated CraftBatchUpsertDTO dto) {
        craftService.batchUpsert(dto);
        return Result.success();
    }


    @Operation(summary = "批量删除工艺")
    @DeleteMapping("/craft/batch/delete")
    public Result<?> batchDelete(@RequestBody @Validated CraftBatchDeleteDTO dto) {
        craftService.batchDelete(dto);
        return Result.success();
    }

    @Operation(summary = "批量同步工艺工序物料")
    @PostMapping("/craft_procedure_material/batch/upsert")
    public Result<?> batchUpsertMaterial(@RequestBody @Validated CraftProcedureMaterialBatchUpsertDTO dto) {
        craftProcedureService.batchUpsertMaterial(dto);
        return Result.success();
    }

    @Operation(summary = "批量删除工艺工序物料")
    @PostMapping("/craft_procedure_material/batch/delete")
    public Result<?> batchDeleteMaterial(@RequestBody @Validated List<Integer> ids) {
        craftProcedureService.batchDeleteMaterial(ids);
        return Result.success();
    }

    @Operation(summary = "批量同步工艺工序用料")
    @PostMapping("/craft_procedure_material_used/batch/upsert")
    public Result<?> batchUpsertMaterialUsed(@RequestBody @Validated CraftProcedureMaterialUsedBatchUpsertDTO dto) {
        craftProcedureService.batchUpsertMaterialUsed(dto);
        return Result.success();
    }

    @Operation(summary = "批量删除工艺工序用料")
    @PostMapping("/craft_procedure_material_used/batch/delete")
    public Result<?> batchDeleteMaterialUsed(@RequestBody @Validated List<Integer> ids) {
        craftProcedureService.batchDeleteMaterialUsed(ids);
        return Result.success();
    }

    @Operation(summary = "批量同步工艺工序设备类型")
    @PostMapping("/craft_procedure_device_type/batch/upsert")
    public Result<?> batchUpsertDeviceType(@RequestBody @Validated CraftProcedureDeviceTypeBatchUpsertDTO dto) {
        craftProcedureService.batchUpsertDeviceType(dto);
        return Result.success();
    }

    @Operation(summary = "批量删除工艺工序设备类型")
    @PostMapping("/craft_procedure_device_type/batch/delete")
    public Result<?> batchDeleteDeviceType(@RequestBody @Validated List<Integer> ids) {
        craftProcedureService.batchDeleteDeviceType(ids);
        return Result.success();
    }

    @Operation(summary = "批量同步工艺参数")
    @PostMapping("/craft_procedure_process_parameter_config/batch/upsert")
    public Result<?> batchUpsertProcessParameterConfig(@RequestBody @Validated CraftProcedureProcessParameterConfigBatchUpsertDTO dto) {
        craftProcedureService.batchUpsertProcessParameterConfig(dto);
        return Result.success();
    }

    @Operation(summary = "批量删除工艺参数")
    @PostMapping("/craft_procedure_process_parameter_config/batch/delete")
    public Result<?> batchDeleteProcessParameterConfig(@RequestBody @Validated List<Integer> ids) {
        craftProcedureService.batchDeleteProcessParameterConfig(ids);
        return Result.success();
    }

    @Operation(summary = "批量同步工艺工序工装")
    @PostMapping("/craft_procedure_process_assembly/batch/upsert")
    public Result<?> batchUpsertProcessAssembly(@RequestBody @Validated CraftProcedureProcessAssemblyBatchUpsertDTO dto) {
        craftProcedureService.batchUpsertProcessAssembly(dto);
        return Result.success();
    }

    @Operation(summary = "批量删除工艺工序工装")
    @PostMapping("/craft_procedure_process_assembly/batch/delete")
    public Result<?> batchDeleteProcessAssembly(@RequestBody @Validated List<Integer> ids) {
        craftProcedureService.batchDeleteProcessAssembly(ids);
        return Result.success();
    }

    @Operation(summary = "批量同步工艺工序人力")
    @PostMapping("/craft_procedure_post/batch/upsert")
    public Result<?> batchUpsertPost(@RequestBody @Validated CraftProcedurePostBatchUpsertDTO dto) {
        craftProcedureService.batchUpsertPost(dto);
        return Result.success();
    }

    @Operation(summary = "批量删除工艺工序人力")
    @PostMapping("/craft_procedure_post/batch/delete")
    public Result<?> batchDeletePost(@RequestBody @Validated List<Integer> ids) {
        craftProcedureService.batchDeletePost(ids);
        return Result.success();
    }

    @Operation(summary = "批量编辑工艺工序工时")
    @PostMapping("/craft_procedure_work_hour/batch/update")
    public Result<?> batchUpsertWorkHour(@RequestBody @Validated CraftProcedureWorkHourBatchUpdateDTO dto) {
        craftProcedureService.batchUpsertWorkHour(dto);
        return Result.success();
    }

    @Operation(summary = "批量编辑工艺工序控制")
    @PostMapping("/craft_procedure_controller_config/batch/update")
    public Result<?> batchUpsertControllerConfig(@RequestBody @Validated CraftProcedureControllerConfigBatchUpdateDTO dto) {
        craftProcedureService.batchUpsertControllerConfig(dto);
        return Result.success();
    }

    @Operation(summary = "批量编辑工艺工序质检方案")
    @PostMapping("/craft_procedure_defect_scheme/batch/update")
    public Result<?> batchUpsertDefectScheme(@RequestBody @Validated CraftProcedureDefectSchemeBatchUpdateDTO dto) {
        craftProcedureService.batchUpsertDefectScheme(dto);
        return Result.success();
    }

    @Operation(summary = "批量编辑工艺工序维修方案")
    @PostMapping("/craft_procedure_maintain_scheme/batch/update")
    public Result<?> batchUpsertMaintainScheme(@RequestBody @Validated CraftProcedureMaintainSchemeBatchUpdateDTO dto) {
        craftProcedureService.batchUpsertMaintainScheme(dto);
        return Result.success();
    }













    @Operation(summary = "查工艺工序物料列表", hidden = true)
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id"),
    })
    @GetMapping("/craft_procedure_material/list")
    public Result<List<CraftProcedureMaterialVO>> craftProcedureMaterialList(@RequestParam Integer craftProcedureId) {
        return Result.success();
    }

    @Operation(summary = "查工艺工序用料列表", hidden = true)
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id"),
    })
    @GetMapping("/craft_procedure_material_used/list")
    public Result<List<CraftProcedureMaterialUsedVO>> craftProcedureMaterialUsedList(@RequestParam Integer craftProcedureId) {
        return Result.success();
    }

    @Operation(summary = "查工艺工序设备类型列表", hidden = true)
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id"),
    })
    @GetMapping("/craft_procedure_device_type/list")
    public Result<List<CraftProcedureDeviceTypeVO>> craftProcedureDeviceTypeList(@RequestParam Integer craftProcedureId) {
        return Result.success();
    }

    @Operation(summary = "查工艺工序参数列表", hidden = true)
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id"),
    })
    @GetMapping("/craft_procedure_parameter")
    public Result<List<CraftProcedureParameterVO>> craftProcedureParameter(@RequestParam Integer craftProcedureId) {
        return Result.success();
    }

    @Operation(summary = "查工艺工序工时", hidden = true)
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id"),
    })
    @GetMapping("/craft_procedure_hour")
    public Result<CraftProcedureHourVO> craftProcedureHour(@RequestParam Integer craftProcedureId) {
        return Result.success();
    }

/*
    @Operation(summary = "查工艺工序附件列表", hidden = true)
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id"),
    })
    @GetMapping("/craft_procedure_file/list")
    public Result<List<CraftProcedureFileVO>> craftProcedureFileList(@RequestParam Integer craftProcedureId) {
        return Result.success();
    }
*/

    @Operation(summary = "查工艺工序控制", hidden = true)
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id"),
    })
    @GetMapping("/craft_procedure_controller")
    public Result<CraftProcedureControllerVO> craftProcedureController(@RequestParam Integer craftProcedureId) {
        return Result.success();
    }

    @Operation(summary = "查工艺工序工装列表", hidden = true)
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id"),
    })
    @GetMapping("/craft_procedure_assembly/list")
    public Result<List<CraftProcedureAssemblyVO>> craftProcedureAssemblyList(@RequestParam Integer craftProcedureId) {
        return Result.success();
    }

    @Operation(summary = "查工艺工序人力列表", hidden = true)
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id"),
    })
    @GetMapping("/craft_procedure_post/list")
    public Result<List<CraftProcedurePostVO>> craftProcedurePostList(@RequestParam Integer craftProcedureId) {
        return Result.success();
    }

    @Operation(summary = "查工艺工序质检")
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id"),
    })
    @GetMapping("/craft_procedure_defect")
    public Result<CraftProcedureDefectVO> craftProcedureDefect(@RequestParam Integer craftProcedureId) {
        ProcedureDefectSchemeEntity schemeEntity = procedureDefectSchemeService.getOneById(craftProcedureId);
        return Result.success(schemeEntity, CraftProcedureDefectVO.class);
    }

    @Operation(summary = "查工艺工序维修", hidden = true)
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id"),
    })
    @GetMapping("/craft_procedure_maintain")
    public Result<CraftProcedureMaintainVO> craftProcedureMaintain(@RequestParam Integer craftProcedureId) {
        return Result.success();
    }
}
