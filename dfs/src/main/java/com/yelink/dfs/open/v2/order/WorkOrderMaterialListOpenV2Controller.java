package com.yelink.dfs.open.v2.order;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.filter.search.impl.WorkOrderMaterialListMaterialSearchHandler;
import com.yelink.dfs.filter.search.impl.WorkOrderMaterialListSearchHandler;
import com.yelink.dfs.open.v2.order.dto.WorkOrderListQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListBatchDeleteDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListBatchInsertDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListBatchUpdateDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListDetailQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListMaterialBatchDeleteDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListMaterialBatchInsertDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListMaterialBatchUpdateDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListSyncDTO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderDetailVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListBatchDeleteResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListBatchInsertResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListBatchUpdateResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListMaterialVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListSyncResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListVO;
import com.yelink.dfs.service.order.WorkOrderMaterialListService;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.filter.domain.WebPageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * @Description: 生产工单用料清单对外接口
 * @Author: zhuangwq
 * @Date: 2022/9/16
 */
@Slf4j
@RestController
@AllArgsConstructor
@Validated
@RequestMapping("/v2/open/work_order/material_lists")
@Tag(name = "任务中心/V2/生产工单用料清单接口")
public class WorkOrderMaterialListOpenV2Controller extends BaseController {

    private WorkOrderMaterialListService workOrderMaterialListService;
    private WorkOrderMaterialListSearchHandler workOrderMaterialListSearchHandler;
    private WorkOrderMaterialListMaterialSearchHandler workOrderMaterialListMaterialSearchHandler;

    /**
     * 查询基础信息
     */
    @Operation(summary = "查询生产工单用料清单列表")
    @PostMapping("/list/search")
    public com.yelink.filter.domain.Result<WebPageResult<WorkOrderMaterialListVO>> searchList(@RequestBody WorkOrderMaterialListQueryDTO queryDTO) {
        return com.yelink.filter.domain.Result.success(workOrderMaterialListSearchHandler.webSearchRead(queryDTO));
    }

    /**
     * 物料行查询
     */
    @Operation(summary = "查询生产工单用料清单物料列表")
    @PostMapping("/materials/list/search")
    public com.yelink.filter.domain.Result<WebPageResult<WorkOrderMaterialListMaterialVO>> materialsListSearch(@RequestBody WorkOrderMaterialListQueryDTO queryDTO) {
        return com.yelink.filter.domain.Result.success(workOrderMaterialListMaterialSearchHandler.webSearchRead(queryDTO));
    }

    /**
     * 生产工单用料清单详情
     *
     * @param dto 详情查询DTO
     * @return 生产工单用料清单详情
     */
    @Operation(summary = "生产工单用料清单详情", description = """
            支持通过生产工单用料清单编号或ID查询详情。
            查询优先级：优先使用编号，编号为空时使用ID。
            编号和ID至少需要提供一个。

            返回完整的生产工单用料清单信息，可通过queryAddition参数选择性查询附加信息：
            - relatedMaterialList: 关联的物料列表
            - materialFields: 物料字段信息

            返回状态码说明：
            DFS.WORK_ORDER_MATERIAL_LIST.0002: 生产工单用料清单不存在
            """)
    @PostMapping("/detail")
    public Result<WorkOrderMaterialListVO> detail(@RequestBody @Valid WorkOrderMaterialListDetailQueryDTO dto) {
        WorkOrderMaterialListVO vo = workOrderMaterialListService.detailV2(dto);
        return Result.success(vo);
    }

    /**
     * 批量新增生产工单用料清单
     *
     * @param dto 批量新增生产工单用料清单DTO
     * @return 新增结果
     */
    @Operation(summary = "批量新增生产工单用料清单", description = """
            批量新增生产工单用料清单，已存在的编号会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。

            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.WORK_ORDER_MATERIAL_LIST.0001: 生产工单用料清单编号已存在
            DFS.WORK_ORDER_MATERIAL_LIST.0003: 生产工单用料清单编号不能为空
            DFS.WORK_ORDER_MATERIAL_LIST.0004: 关联单据编号不能为空
            DFS.WORK_ORDER_MATERIAL_LIST.0011: 关联的生产工单不存在
            DFS.WORK_ORDER_MATERIAL_LIST.0008: 生产工单用料清单关联的物料不存在
            DFS.WORK_ORDER_MATERIAL_LIST.0006: 生产工单用料清单数据校验错误
            DFS.BOM.0003: BOM不存在
            """)
    @PostMapping("/batch/add")
    public Result<WorkOrderMaterialListBatchInsertResultVO> batchInsert(@RequestBody @Valid WorkOrderMaterialListBatchInsertDTO dto) {
        try {
            WorkOrderMaterialListBatchInsertResultVO result = workOrderMaterialListService.batchInsert(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            WorkOrderMaterialListBatchInsertResultVO result = e.getOperationResult(WorkOrderMaterialListBatchInsertResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量更新生产工单用料清单
     *
     * @param dto 批量更新生产工单用料清单DTO
     * @return 更新结果
     */
    @Operation(summary = "批量更新生产工单用料清单", description = """
            批量更新生产工单用料清单，只更新已存在的编号，不存在的编号会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。

            子物料处理逻辑（重要）：
            - id字段不为空的子物料：进行更新操作，保留现有数据中未传入的字段
            - id字段为空的子物料：进行新增操作，作为新的子物料行处理
            - 支持混合操作：同一个用料清单可以同时包含更新和新增的子物料
            - 数据保护：现有子物料的未更新字段会被自动保留，避免数据丢失
            - 重复编码：支持相同物料编码但不同SKU的子物料处理

            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.WORK_ORDER_MATERIAL_LIST.0002: 生产工单用料清单不存在
            DFS.WORK_ORDER_MATERIAL_LIST.0003: 生产工单用料清单编号不能为空
            DFS.WORK_ORDER_MATERIAL_LIST.0004: 关联单据编号不能为空
            DFS.WORK_ORDER_MATERIAL_LIST.0011: 关联的生产工单不存在
            DFS.WORK_ORDER_MATERIAL_LIST.0008: 生产工单用料清单关联的物料不存在
            DFS.WORK_ORDER_MATERIAL_LIST.0006: 生产工单用料清单数据校验错误
            DFS.BOM.0003: BOM不存在
            """)
    @PostMapping("/batch/update")
    public Result<WorkOrderMaterialListBatchUpdateResultVO> batchUpdate(@RequestBody @Valid WorkOrderMaterialListBatchUpdateDTO dto) {
        try {
            WorkOrderMaterialListBatchUpdateResultVO result = workOrderMaterialListService.batchUpdate(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            WorkOrderMaterialListBatchUpdateResultVO result = e.getOperationResult(WorkOrderMaterialListBatchUpdateResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量删除生产工单用料清单
     *
     * @param dto 批量删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    @Operation(summary = "批量删除生产工单用料清单", description = """
            删除生产工单用料清单会进行完整的业务校验，只有创建状态的用料清单才能被删除。
            批量操作保证事务一致性：要么全部成功，要么全部失败。

            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.WORK_ORDER_MATERIAL_LIST.0002: 生产工单用料清单不存在
            DFS.WORK_ORDER_MATERIAL_LIST.0003: 生产工单用料清单编号不能为空
            DFS.WORK_ORDER_MATERIAL_LIST.0005: 生产工单用料清单状态不符合删除条件
            DFS.WORK_ORDER_MATERIAL_LIST.0006: 生产工单用料清单数据校验错误
            """)
    @DeleteMapping("/batch/delete")
    public Result<WorkOrderMaterialListBatchDeleteResultVO> batchDelete(@RequestBody @Valid WorkOrderMaterialListBatchDeleteDTO dto) {
        try {
            WorkOrderMaterialListBatchDeleteResultVO result = workOrderMaterialListService.batchDelete(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            WorkOrderMaterialListBatchDeleteResultVO result = e.getOperationResult(WorkOrderMaterialListBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 同步生产工单用料清单
     *
     * @param request 包含生产工单用料清单列表的请求对象
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    @Operation(summary = "同步生产工单用料清单", description = """
            唯一标识:生产工单用料清单编号，不存在新增，存在则更新。
            返回详细的同步结果，包括新增、更新和失败的记录信息。

            子物料处理逻辑（重要）：
            - 新增用料清单：所有子物料都作为新增处理
            - 更新用料清单：
              * id字段不为空的子物料：进行更新操作，智能合并现有数据
              * id字段为空的子物料：进行新增操作，作为新的子物料行
              * 支持混合操作：同一个用料清单可以同时包含更新和新增的子物料
              * 数据保护：现有子物料的未更新字段会被自动保留
              * 重复编码：支持相同物料编码但不同SKU的子物料处理

            返回状态码说明：
            DFS.WORK_ORDER_MATERIAL_LIST.0003: 生产工单用料清单编号不能为空
            DFS.WORK_ORDER_MATERIAL_LIST.0004: 关联单据编号不能为空
            DFS.WORK_ORDER_MATERIAL_LIST.0011: 关联的生产工单不存在
            DFS.WORK_ORDER_MATERIAL_LIST.0008: 生产工单用料清单关联的物料不存在
            DFS.WORK_ORDER_MATERIAL_LIST.0007: 生产工单用料清单同步失败
            DFS.WORK_ORDER_MATERIAL_LIST.0006: 生产工单用料清单数据校验错误
            DFS.BOM.0003: BOM不存在
            """)
    @PostMapping("/upsert")
    public Result<WorkOrderMaterialListSyncResultVO> sync(@RequestBody @Valid WorkOrderMaterialListSyncDTO request) {
        try {
            WorkOrderMaterialListSyncResultVO result = workOrderMaterialListService.sync(request.getMaterialLists());
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            WorkOrderMaterialListSyncResultVO result = e.getOperationResult(WorkOrderMaterialListSyncResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量新增生产工单用料清单物料行
     *
     * @param dto 生产工单用料清单物料行新增DTO
     * @return 新增的物料行ID列表
     */
    @Operation(summary = "批量新增生产工单用料清单物料行", description = """
            批量新增生产工单用料清单物料行，会对物料行进行完整的业务处理。

            支持通过生产工单用料清单编号关联物料行，自动设置默认值。
            支持通过skuName查找对应的skuId，推荐使用skuName而不是skuId。
            返回新增的物料行ID列表，可用于后续的更新或删除操作。

            返回状态码说明：
            DFS.WORK_ORDER_MATERIAL_LIST.0009: 生产工单用料清单物料编码不能为空
            DFS.WORK_ORDER_MATERIAL_LIST.0008: 生产工单用料清单关联的物料不存在
            DFS.WORK_ORDER_MATERIAL_LIST.0002: 生产工单用料清单不存在
            DFS.WORK_ORDER_MATERIAL_LIST.0003: 生产工单用料清单编号不能为空
            DFS.WORK_ORDER_MATERIAL_LIST.0006: 生产工单用料清单数据校验错误
            """)
    @PostMapping("/materials/batch/add")
    public Result<List<Integer>> batchAddMaterials(@RequestBody @Valid WorkOrderMaterialListMaterialBatchInsertDTO dto) {
        List<Integer> ids = workOrderMaterialListService.batchInsertMaterials(dto);
        return Result.success(ids);
    }

    /**
     * 批量更新生产工单用料清单物料行
     *
     * @param dto 生产工单用料清单物料行更新DTO
     * @return 更新的物料行ID列表
     */
    @Operation(summary = "批量更新生产工单用料清单物料行", description = """
            批量更新生产工单用料清单物料行，会对物料行进行完整的业务处理。

            需要传入物料行的ID进行更新，支持通过生产工单用料清单编号关联。
            支持通过skuName查找对应的skuId，推荐使用skuName而不是skuId。
            返回更新的物料行ID列表。

            返回状态码说明：
            DFS.WORK_ORDER_MATERIAL_LIST.0010: 生产工单用料清单物料ID不能为空
            DFS.WORK_ORDER_MATERIAL_LIST.0008: 生产工单用料清单关联的物料不存在
            DFS.WORK_ORDER_MATERIAL_LIST.0002: 生产工单用料清单不存在
            DFS.WORK_ORDER_MATERIAL_LIST.0003: 生产工单用料清单编号不能为空
            DFS.WORK_ORDER_MATERIAL_LIST.0006: 生产工单用料清单数据校验错误
            """)
    @PostMapping("/materials/batch/update")
    public Result<List<Integer>> batchUpdateMaterials(@RequestBody @Valid WorkOrderMaterialListMaterialBatchUpdateDTO dto) {
        List<Integer> ids = workOrderMaterialListService.batchUpdateMaterials(dto);
        return Result.success(ids);
    }

    /**
     * 批量删除生产工单用料清单物料行
     *
     * @param dto 生产工单用料清单物料行删除DTO
     * @return 删除的物料行ID列表
     */
    @Operation(summary = "批量删除生产工单用料清单物料行", description = """
            批量删除生产工单用料清单物料行。

            删除操作说明：
            1. 删除指定ID的生产工单用料清单物料行记录
            2. 会进行相关的业务校验

            返回状态码说明：
            DFS.WORK_ORDER_MATERIAL_LIST.0010: 生产工单用料清单物料ID不能为空
            DFS.WORK_ORDER_MATERIAL_LIST.0006: 生产工单用料清单数据校验错误
            """)
    @DeleteMapping("/materials/batch/delete")
    public Result<List<Integer>> batchDeleteMaterials(@RequestBody @Valid WorkOrderMaterialListMaterialBatchDeleteDTO dto) {
        List<Integer> ids = workOrderMaterialListService.batchDeleteMaterials(dto);
        return Result.success(ids);
    }

}
