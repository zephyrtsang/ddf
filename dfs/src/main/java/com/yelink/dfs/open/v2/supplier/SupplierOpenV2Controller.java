package com.yelink.dfs.open.v2.supplier;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.supplier.dto.MaterialUpdateInsertDTO;
import com.yelink.dfs.open.v1.supplier.dto.SupplierInsertOrUpdateDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierBatchInsertDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierBatchUpdateDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierDeleteDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierDetailQueryDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierMaterialBatchDeleteDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierMaterialBatchInsertDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierMaterialBatchUpdateDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierMaterialDetailQueryDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierMaterialQueryDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierListDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierMaterialListDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierQueryDTO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierBatchDeleteResultVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierBatchInsertResultVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierBatchUpdateResultVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierFieldDetailVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierMaterialBatchOperationResultVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierMaterialDetailVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierMaterialSyncResultVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierMaterialVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierSyncResultVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierVO;
import com.yelink.dfs.service.supplier.SupplierMaterialService;
import com.yelink.dfs.service.supplier.SupplierService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * 供应商信息接口V2
 *
 * @author idea
 */
@Slf4j
@RestController
@AllArgsConstructor
@Validated
@RequestMapping("/v2/open/suppliers")
@Tag(name = "工作中心/V2/供应商档案接口")
public class SupplierOpenV2Controller extends BaseController {

    private SupplierMaterialService supplierMaterialService;
    private SupplierService supplierService;

    /**
     * 同步供应商档案
     *
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    @Operation(summary = "同步供应商档案", description = """
            唯一标识:供应商编码，不存在新增，存在则更新。
            返回详细的同步结果，包括新增、更新和失败的记录信息。
            返回状态码说明：
            8508: 供应商名称重复
            9550: 单据未经审批""")
    @PostMapping("/upsert")
    public Result<SupplierSyncResultVO> sync(@RequestBody @Valid SupplierListDTO request) {
        SupplierSyncResultVO result = supplierService.syncSuppliers(request.getSuppliers());
        return Result.success(result);
    }

    /**
     * 查询供应商列表
     *
     * @return
     */
    @PostMapping("/list")
    @Operation(summary = "查询供应商列表")
    public Result<PageResult<SupplierVO>> getList(@RequestBody SupplierQueryDTO dto) {
        Page<SupplierVO> page = supplierService.getList2(dto);
        return Result.success(page);
    }

    /**
     * 查询供应商档案详情
     *
     * @param dto 查询参数
     * @return 供应商档案详情
     */
    @Operation(summary = "查询供应商档案详情", description = "查询供应商档案详情")
    @PostMapping("/detail")
    public Result<SupplierFieldDetailVO> detail(@RequestBody SupplierDetailQueryDTO dto) {
        SupplierFieldDetailVO vo = supplierService.getSupplierDetail(dto);
        return Result.success(vo);
    }

    /**
     * 批量新增供应商档案
     *
     * @param dto 批量新增供应商档案DTO
     * @return 新增结果
     */
    @Operation(summary = "批量新增供应商档案", description = """
            批量新增供应商档案，已存在的供应商编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            8508: 供应商名称重复
            8507: 供应商编码重复
            5142: 传入的参数不能为空""")
    @PostMapping("/batch/add")
    public Result<SupplierBatchInsertResultVO> batchAdd(@RequestBody @Valid SupplierBatchInsertDTO dto) {
        if (CollectionUtils.isEmpty(dto.getSuppliers())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            SupplierBatchInsertResultVO result = supplierService.batchInsertSuppliers(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            SupplierBatchInsertResultVO result = e.getOperationResult(SupplierBatchInsertResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量更新供应商档案
     *
     * @param dto 批量更新供应商档案DTO
     * @return 更新结果
     */
    @Operation(summary = "批量更新供应商档案", description = """
            批量更新供应商档案，只更新已存在的供应商编码，不存在的供应商编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            8508: 供应商名称重复
            8519: 供应商不存在
            5142: 传入的参数不能为空""")
    @PostMapping("/batch/update")
    public Result<SupplierBatchUpdateResultVO> batchUpdate(@RequestBody @Valid SupplierBatchUpdateDTO dto) {
        if (CollectionUtils.isEmpty(dto.getSuppliers())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            SupplierBatchUpdateResultVO result = supplierService.batchUpdateSuppliers(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            SupplierBatchUpdateResultVO result = e.getOperationResult(SupplierBatchUpdateResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量删除供应商档案
     *
     * @param dto 批量删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    @Operation(summary = "批量删除供应商档案", description = """
            删除供应商档案会将供应商物料一并删除。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            1008: 请求参数错误
            8519: 供应商不存在
            8520: 供应商档案编码状态不符合删除条件""")
    @DeleteMapping("/batch/delete")
    public Result<SupplierBatchDeleteResultVO> batchDelete(@RequestBody SupplierDeleteDTO dto) {
        try {
            SupplierBatchDeleteResultVO result = supplierService.batchDeleteSuppliers(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            SupplierBatchDeleteResultVO result = e.getOperationResult(SupplierBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }


    // 以下是供应商物料清单的V2接口

    /**
     * 同步供应商物料清单
     *
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    @Operation(summary = "同步供应商物料清单", description = """
            唯一标识:供应商编码+物料编码，不存在新增，存在则更新。
            供应商物料状态：1-创建 2-生效 3-停用 4-废弃
            返回详细的同步结果，包括新增、更新和失败的记录信息。
            返回状态码说明：
            8519: 供应商不存在
            1586: 物料不存在
            8522: 供应商物料状态值无效""")
    @PostMapping("/material/upsert")
    public Result<SupplierMaterialSyncResultVO> syncMaterials(@RequestBody @Valid SupplierMaterialListDTO request) {
        SupplierMaterialSyncResultVO result = supplierService.syncMaterials(request.getMaterials());
        return Result.success(result);
    }

    /**
     * 查询供应商物料清单列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/material/list")
    @Operation(summary = "查询供应商物料清单列表")
    public Result<PageResult<SupplierMaterialVO>> getSupplierMaterialList(@RequestBody SupplierMaterialQueryDTO dto) {
        return Result.success(supplierMaterialService.getSupplierMaterialList2(dto));
    }

    /**
     * 查询供应商物料详情
     *
     * @param dto 查询参数
     * @return 供应商物料详情
     */
    @Operation(summary = "查询供应商物料详情", description = "查询供应商物料详情")
    @PostMapping("/material/detail")
    public Result<SupplierMaterialDetailVO> getMaterialDetail(@RequestBody SupplierMaterialDetailQueryDTO dto) {
        SupplierMaterialDetailVO vo = supplierService.getMaterialDetail(dto);
        return Result.success(vo);
    }

    /**
     * 批量新增供应商物料
     *
     * @param dto 批量新增供应商物料DTO
     * @return 新增结果
     */
    @Operation(summary = "批量新增供应商物料", description = """
            批量新增供应商物料，支持多个供应商对应多个物料的批量操作，已存在的供应商物料会返回失败信息。
            供应商物料状态：1-创建 2-生效 3-停用 4-废弃
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            8519: 供应商不存在
            1586: 物料不存在
            8522: 供应商物料状态值无效
            5142: 传入的参数不能为空""")
    @PostMapping("/material/batch/add")
    public Result<SupplierMaterialBatchOperationResultVO> batchAddMaterials(@RequestBody @Valid SupplierMaterialBatchInsertDTO dto) {
        if (CollectionUtils.isEmpty(dto.getMaterials())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            SupplierMaterialBatchOperationResultVO result = supplierService.batchInsertMaterials(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            SupplierMaterialBatchOperationResultVO result = e.getOperationResult(SupplierMaterialBatchOperationResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量更新供应商物料
     *
     * @param dto 批量更新供应商物料DTO
     * @return 更新结果
     */
    @Operation(summary = "批量更新供应商物料", description = """
            批量更新供应商物料，支持多个供应商对应多个物料的批量操作，只更新已存在的供应商物料，不存在的供应商物料会返回失败信息。
            供应商物料状态：1-创建 2-生效 3-停用 4-废弃
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            8519: 供应商不存在
            1586: 物料不存在
            8521: 供应商物料不存在
            8522: 供应商物料状态值无效
            5142: 传入的参数不能为空""")
    @PostMapping("/material/batch/update")
    public Result<SupplierMaterialBatchOperationResultVO> batchUpdateMaterials(@RequestBody @Valid SupplierMaterialBatchUpdateDTO dto) {
        if (CollectionUtils.isEmpty(dto.getMaterials())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            SupplierMaterialBatchOperationResultVO result = supplierService.batchUpdateMaterials(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            SupplierMaterialBatchOperationResultVO result = e.getOperationResult(SupplierMaterialBatchOperationResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量删除供应商物料
     *
     * @param dto 批量删除供应商物料DTO
     * @return 删除结果
     */
    @Operation(summary = "批量删除供应商物料", description = """
            批量删除供应商物料，支持多个供应商对应多个物料的批量操作，删除前自动进行完整的业务校验，删除失败会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            1587: 供应商物料不存在
            5142: 传入的参数不能为空""")
    @DeleteMapping("/material/batch/delete")
    public Result<SupplierMaterialBatchOperationResultVO> batchDeleteMaterials(@RequestBody @Valid SupplierMaterialBatchDeleteDTO dto) {
        if (CollectionUtils.isEmpty(dto.getMaterials())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            SupplierMaterialBatchOperationResultVO result = supplierService.batchDeleteMaterials(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            SupplierMaterialBatchOperationResultVO result = e.getOperationResult(SupplierMaterialBatchOperationResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }
}
