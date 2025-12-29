package com.yelink.dfs.open.v2.model;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v2.model.dto.ProductionLineBatchInsertDTO;
import com.yelink.dfs.open.v2.model.dto.ProductionLineBatchUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.ProductionLineDeleteDTO;
import com.yelink.dfs.open.v2.model.dto.ProductionLineDetailQueryDTO;
import com.yelink.dfs.open.v2.model.dto.ProductionLineListDTO;
import com.yelink.dfs.open.v2.model.dto.ProductionLineQueryDTO;
import com.yelink.dfs.open.v2.model.vo.ProductionLineBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.ProductionLineBatchInsertResultVO;
import com.yelink.dfs.open.v2.model.vo.ProductionLineBatchUpdateResultVO;
import com.yelink.dfs.open.v2.model.vo.ProductionLineListVO;
import com.yelink.dfs.open.v2.model.vo.ProductionLineSyncResultVO;
import com.yelink.dfs.service.manufacture.ProductionLineService;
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


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2025/4/27
 */
@Tag(name = "工作中心/V2/制造单元接口")
@Slf4j
@RestController
@RequestMapping("/v2/open/line")
@AllArgsConstructor
@Validated
public class ProductionLineOpenV2Controller extends BaseController {

    private ProductionLineService lineService;


    /**
     * 查询制造单元列表
     *
     * @return
     */
    @Operation(summary = "查询制造单元列表", description = "默认查询基础信息，可通过参数选择性查询制造单元的附加信息")
    @PostMapping("/list")
    public Result<PageResult<ProductionLineListVO>> list(@RequestBody ProductionLineQueryDTO dto) {
        return Result.success(lineService.getList2(dto));
    }

    /**
     * 制造单元详情
     *
     * @param dto 详情查询DTO
     * @return 制造单元详情
     */
    @Operation(summary = "制造单元详情", description = """
            支持通过制造单元编码或ID查询详情。
            查询优先级：优先使用制造单元编码，编码为空时使用ID。
            编码和ID至少需要提供一个。
            返回完整的制造单元信息，包括关联的厂区、车间、单位、类型等详细信息。
            返回状态码说明：
            DFS.PRODUCTION_LINE.0002: 制造单元不存在""")
    @PostMapping("/detail")
    public Result<ProductionLineListVO> detail(@RequestBody ProductionLineDetailQueryDTO dto) {
        ProductionLineListVO vo = lineService.detailV2(dto);
        return Result.success(vo);
    }

    /**
     * 批量新增制造单元
     *
     * @param dto 批量新增制造单元DTO
     * @return 新增结果
     */
    @Operation(summary = "批量新增制造单元", description = """
            批量新增制造单元，已存在的制造单元编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.PRODUCTION_LINE.0001: 制造单元编码已存在
            DFS.PRODUCTION_LINE.0004: 制造单元名称不能为空
            DFS.PRODUCTION_LINE.0006: 制造单元数据校验错误""")
    @PostMapping("/batch/add")
    public Result<ProductionLineBatchInsertResultVO> batchAdd(@RequestBody @Valid ProductionLineBatchInsertDTO dto) {
        if (CollectionUtils.isEmpty(dto.getProductionLines())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            ProductionLineBatchInsertResultVO result = lineService.batchInsertProductionLines(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            ProductionLineBatchInsertResultVO result = e.getOperationResult(ProductionLineBatchInsertResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量更新制造单元
     *
     * @param dto 批量更新制造单元DTO
     * @return 更新结果
     */
    @Operation(summary = "批量更新制造单元", description = """
            批量更新制造单元，只更新已存在的制造单元编码，不存在的制造单元编码会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.PRODUCTION_LINE.0002: 制造单元不存在
            DFS.PRODUCTION_LINE.0003: 制造单元编码不能为空
            DFS.PRODUCTION_LINE.0006: 制造单元数据校验错误""")
    @PostMapping("/batch/update")
    public Result<ProductionLineBatchUpdateResultVO> batchUpdate(@RequestBody @Valid ProductionLineBatchUpdateDTO dto) {
        if (CollectionUtils.isEmpty(dto.getProductionLines())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            ProductionLineBatchUpdateResultVO result = lineService.batchUpdateProductionLines(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            ProductionLineBatchUpdateResultVO result = e.getOperationResult(ProductionLineBatchUpdateResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量删除制造单元
     *
     * @param dto 批量删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    @Operation(summary = "批量删除制造单元", description = """
            删除制造单元会进行完整的业务校验。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.PRODUCTION_LINE.0002: 制造单元不存在
            DFS.PRODUCTION_LINE.0005: 制造单元状态不符合删除条件
            DFS.PRODUCTION_LINE.0006: 制造单元数据校验错误""")
    @DeleteMapping("/batch/delete")
    public Result<ProductionLineBatchDeleteResultVO> batchDelete(@RequestBody ProductionLineDeleteDTO dto) {
        try {
            ProductionLineBatchDeleteResultVO result = lineService.batchDeleteProductionLines(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            ProductionLineBatchDeleteResultVO result = e.getOperationResult(ProductionLineBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 同步制造单元
     *
     * @param request 包含制造单元列表的请求对象
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    @Operation(summary = "同步制造单元", description = """
            唯一标识:制造单元编码，不存在新增，存在则更新。
            返回详细的同步结果，包括新增、更新和失败的记录信息。
            返回状态码说明：
            DFS.PRODUCTION_LINE.0004: 制造单元名称不能为空
            DFS.PRODUCTION_LINE.0007: 制造单元同步失败
            车间名称不存在: 指定的车间名称在系统中不存在
            DFS.MODEL.0004: 存在不属于系统的类型
            DFS.USER.0001: 用户已被禁用或删除
            员工账号不存在: 绑定的员工账号在系统中不存在""")
    @PostMapping("/upsert")
    public Result<ProductionLineSyncResultVO> sync(@RequestBody @Valid ProductionLineListDTO request) {
        ProductionLineSyncResultVO result = lineService.syncProductionLines(request.getProductionLines());
        return Result.success(result);
    }

}
