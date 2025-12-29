package com.yelink.dfs.open.v2.procedure;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.open.v2.procedure.dto.ProcedureBatchAddDTO;
import com.yelink.dfs.open.v2.procedure.dto.ProcedureBatchDeleteDTO;
import com.yelink.dfs.open.v2.procedure.dto.ProcedureBatchUpdateDTO;
import com.yelink.dfs.open.v2.procedure.dto.ProcedureDetailQueryDTO;
import com.yelink.dfs.open.v2.procedure.dto.ProcedureQueryDTO;
import com.yelink.dfs.open.v2.procedure.vo.ProcedureVO;
import com.yelink.dfs.service.product.ProcedureService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author shenzm
 * @description 工序接口V2
 * @Date 2022/10/9
 */
@Tag(name = "工艺中心/V2/工序接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/procedures")
public class ProcedureOpenV2Controller extends BaseController {

    private ProcedureService procedureService;

    /**
     * 查询工序列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询工序列表", description = "查询工序列表")
    @PostMapping("/list")
    public Result<PageResult<ProcedureVO>> list(@RequestBody ProcedureQueryDTO dto) {
        Page<ProcedureEntity> page = procedureService.getList(dto);
        return Result.success(page, ProcedureVO.class);
    }

    @Operation(summary = "查询工序详情")
    @PostMapping("/detail")
    public Result<ProcedureVO> detail(@RequestBody ProcedureDetailQueryDTO dto) {
        ProcedureVO vo = procedureService.detail(dto);
        return Result.success(vo);
    }

    @Operation(summary = "批量新增工序")
    @PostMapping("/batch/add")
    public Result<?> batchAdd(@RequestBody @Validated ProcedureBatchAddDTO dto) {
        procedureService.batchAdd(dto);
        return Result.success();
    }

    @Operation(summary = "批量更新工序")
    @PostMapping("/batch/update")
    public Result<?> batchUpdate(@RequestBody @Validated ProcedureBatchUpdateDTO dto) {
        procedureService.batchUpdate(dto);
        return Result.success();
    }


    @Operation(summary = "批量同步工序")
    @PostMapping("/batch/upsert")
    public Result<?> batchUpsert(@RequestBody @Validated ProcedureBatchUpdateDTO dto) {
        procedureService.batchUpsert(dto);
        return Result.success();
    }

    @Operation(summary = "批量删除工序")
    @DeleteMapping("/batch/delete")
    public Result<?> batchDelete(@RequestBody ProcedureBatchDeleteDTO dto) {
        procedureService.batchDelete(dto);
        return Result.success();
    }
}
