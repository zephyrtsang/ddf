package com.yelink.dfs.open.v2.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.filter.search.impl.WorkOrderSearchHandler;
import com.yelink.dfs.open.v1.workOrder.dto.WorkOrderNumberDTO;
import com.yelink.dfs.open.v1.workOrder.dto.WorkOrderUpdateInsertDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderBatchInsertDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderDeleteDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderDetailQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderListQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderProcedureQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderStateChangeDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderUpdateDTO;
import com.yelink.dfs.open.v2.order.service.WorkOrderOpenService;
import com.yelink.dfs.open.v2.order.vo.WorkOrderBasicUnitRelationVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderBatchDeleteResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderBatchInsertResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderBatchUpdateResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderDetailVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderSyncResultVO;
import com.yelink.dfs.service.order.WorkOrderExtendService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.order.WorkOrderSubService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.dfs.WorkOrderProductBasicUnitChangeDTO;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.filter.domain.WebPageResult;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * @Description: 生产工单对外接口
 * @Author: zhuangwq
 * @Date: 2022/9/16
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/work_orders")
@Tag(name = "任务中心/V2/生产工单接口")
public class WorkOrderOpenV2Controller extends BaseController {

    private WorkOrderOpenService workOrderOpenService;
    private WorkOrderExtendService workOrderExtendService;
    private WorkOrderService workOrderService;
    private WorkOrderSubService workOrderSubService;
    private WorkOrderSearchHandler workOrderSearchHandler;

    /**
     * 同步生产工单
     *
     * @param dtos 需要同步的生产工单列表
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    @Operation(summary = "同步生产工单", description = """
            唯一标识:生产工单号，不存在新增，存在则更新。
            返回详细的同步结果，包括新增、更新和失败的记录信息。
            返回状态码说明：
            DFS.WORK_ORDER.0007: 工单号不能为空
            DFS.WORK_ORDER.0010: 工单同步失败
            5130: 未找到相关产线
            3012: 用户不存在
            1101: 客户不存在
            1262: 生产订单不存在
            1263: 销售订单不存在
            1575: 工艺不存在
            1591: 工序定义不存在
            1592: 工艺工序不存在
            5143: 工作中心不存在
            3223: 班组不存在
            4555: 设备不存在
            1587: 客户物料不存在""")
    @PostMapping("/upsert")
    public Result<WorkOrderSyncResultVO> sync(@RequestBody List<WorkOrderUpdateInsertDTO> dtos) {
        WorkOrderSyncResultVO result = workOrderSubService.sync(dtos);
        return Result.success(result);
    }

    /**
     * 查询生产工单列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询生产工单列表", description = "默认查询基础信息，可通过参数选择性查询工单的附加信息", hidden = true)
    @PostMapping("/list")
    public Result<PageResult<WorkOrderDetailVO>> list(@RequestBody WorkOrderListQueryDTO dto) {
        Page<WorkOrderDetailVO> page = workOrderOpenService.getList(dto);
        return Result.success(page);
    }

    /**
     * 查询基础信息
     */
    @Operation(summary = "查询生产工单列表", description = "默认查询基础信息，可通过参数选择性查询工单的附加信息")
    @PostMapping("/list/search")
    public com.yelink.filter.domain.Result<WebPageResult<WorkOrderDetailVO>> searchList(@RequestBody WorkOrderListQueryDTO queryDTO) {
        return com.yelink.filter.domain.Result.success(workOrderSearchHandler.webSearchRead(queryDTO));
    }

    /**
     * 查询生产工单详情
     *
     * @param dto
     * @return
     */
    @PostMapping("/detail")
    @Operation(summary = "查询生产工单详情", description = "默认查询基础信息，可通过参数选择性查询工单的附加信息")
    public Result<WorkOrderDetailVO> getWorkOrderDetailInfo(@RequestBody WorkOrderDetailQueryDTO dto) {
        return Result.success(workOrderOpenService.getWorkOrderDetailInfo(dto));
    }

    /**
     * 批量新增生产工单
     *
     * @param dto 批量新增生产工单DTO
     * @return 新增结果
     */
    @Operation(summary = "批量新增生产工单", description = """
            批量新增生产工单，已存在的工单号会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.WORK_ORDER.0005: 工单号已存在
            DFS.WORK_ORDER.0007: 工单号不能为空
            DFS.WORK_ORDER.0009: 工单数据校验错误
            5130: 未找到相关产线
            3012: 用户不存在
            1101: 客户不存在
            1262: 生产订单不存在
            1263: 销售订单不存在
            1575: 工艺不存在
            1591: 工序定义不存在
            1592: 工艺工序不存在
            5143: 工作中心不存在
            3223: 班组不存在
            4555: 设备不存在
            1587: 客户物料不存在""")
    @PostMapping("/batch/add")
    public Result<WorkOrderBatchInsertResultVO> batchAdd(@RequestBody @Valid WorkOrderBatchInsertDTO dto) {
        if (CollectionUtils.isEmpty(dto.getWorkOrders())) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            WorkOrderBatchInsertResultVO result = workOrderSubService.batchInsertWorkOrders(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            WorkOrderBatchInsertResultVO result = e.getOperationResult(WorkOrderBatchInsertResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量更新生产工单
     *
     * @param updateList 批量更新生产工单DTO
     * @return 更新结果
     */
    @Operation(summary = "批量更新生产工单", description = """
            批量更新生产工单，只更新已存在的工单号，不存在的工单号会返回失败信息。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.WORK_ORDER.0006: 工单不存在
            DFS.WORK_ORDER.0007: 工单号不能为空
            DFS.WORK_ORDER.0009: 工单数据校验错误
            5130: 未找到相关产线
            3012: 用户不存在
            1101: 客户不存在
            1262: 生产订单不存在
            1263: 销售订单不存在
            1575: 工艺不存在
            1591: 工序定义不存在
            1592: 工艺工序不存在
            5143: 工作中心不存在
            3223: 班组不存在
            4555: 设备不存在
            1587: 客户物料不存在""")
    @PostMapping("/batch/update")
    public Result<WorkOrderBatchUpdateResultVO> batchUpdate(@RequestBody @Valid List<WorkOrderUpdateDTO> updateList) {
        if (CollectionUtils.isEmpty(updateList)) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        try {
            WorkOrderBatchUpdateResultVO result = workOrderOpenService.batchUpdateWorkOrders(updateList);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            WorkOrderBatchUpdateResultVO result = e.getOperationResult(WorkOrderBatchUpdateResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 批量删除生产工单
     *
     * @param dto 批量删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    @Operation(summary = "批量删除生产工单", description = """
            删除生产工单会进行完整的业务校验。
            批量操作保证事务一致性：要么全部成功，要么全部失败。
            如果存在失败项，会返回详细的失败信息，包括成功和失败的记录详情。
            返回状态码说明：
            DFS.WORK_ORDER.0006: 工单不存在
            DFS.WORK_ORDER.0008: 工单状态不符合删除条件
            DFS.WORK_ORDER.0009: 工单数据校验错误""")
    @DeleteMapping("/batch/delete")
    public Result<WorkOrderBatchDeleteResultVO> batchDelete(@RequestBody WorkOrderDeleteDTO dto) {
        try {
            WorkOrderBatchDeleteResultVO result = workOrderSubService.batchDeleteWorkOrders(dto);
            return Result.success(result);
        } catch (BatchOperationException e) {
            // 批量操作失败，返回包含失败详情的结果
            WorkOrderBatchDeleteResultVO result = e.getOperationResult(WorkOrderBatchDeleteResultVO.class);
            return Result.success(result, e.getMessage());
        }
    }

    /**
     * 查询工单工作中心下所有可选的生产基本单元列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/get/all/product_basic_unit")
    @Operation(summary = "查询工单工作中心下所有可选的生产基本单元列表", description = "查询工单工作中心下所有可选的生产基本单元列表")
    public Result<List<WorkOrderBasicUnitRelationVO>> getWorkOrderAllProductBasicUnit(@RequestBody WorkOrderNumberDTO dto) {
        return Result.success(workOrderExtendService.getWorkOrderAllProductBasicUnit(dto));
    }

    /**
     * 修改工单需要投产的生产基本单元
     *
     * @param changeDTO
     * @return
     */
    @Operation(summary = "工单投产时修改工单需要投产的生产基本单元", description = """
            返回状态码说明：
            DFS.WORK_ORDER.0001：投产时必须至少选择一个生产基本单元
            """)
    @PostMapping("/change/work_order/invest/product_basic_unit")
    public Result<Void> changeWorkOrderInvestProductBasicUnit(@RequestBody WorkOrderProductBasicUnitChangeDTO changeDTO) {
        changeDTO.setUsername(StringUtils.isNotBlank(changeDTO.getUsername()) ? changeDTO.getUsername() :getUsername());
        workOrderExtendService.changeWorkOrderInvestProductBasicUnit(changeDTO);
        return Result.success();
    }

    /**
     * 工单状态变更
     *
     * @param list
     */
    @Operation(summary = "工位机工单状态变更", description = """
            工单只能变更为投产、挂起、完成态
            返回状态码说明：
            DFS.WORK_ORDER.0002：此工单已完成，无法操作
            DFS.WORK_ORDER.0003：投产时间不能晚于当前时间
            """
    )
    @PostMapping("/batch/update/state")
    public Result<Void> changeWorkOrderState(@RequestBody List<WorkOrderStateChangeDTO> list) {
        workOrderOpenService.changeWorkOrderState(list);
        return Result.success();
    }

    /**
     * 根据工序id查询工单列表
     *
     * @return
     */
    @PostMapping("/list/by/procedure")
    @Operation(summary = "根据工序id查询工单列表", description = "根据工序id查询工单列表，状态为投产、挂起、生效，根据用户进行数据隔离")
    public Result<PageResult<WorkOrderDetailVO>> getWorkOrderListByProcedure(@RequestBody @Valid WorkOrderProcedureQueryDTO dto) {
        String username = dto.getUsername();
        if (StringUtils.isBlank(username)) {
            username = getUsername();
        }
        Page<WorkOrderEntity> page = workOrderService.getWorkOrderListByProcedure(dto.getProcedureId(), dto.getCurrent(), dto.getSize(), username);
        return Result.covertPageSuccess(page, workOrderOpenService::getDetailVO);
    }
}
